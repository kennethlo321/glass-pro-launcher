package com.glassprolauncher;

import android.graphics.Bitmap;
import android.graphics.SurfaceTexture;
import android.media.MediaCodec;
import android.media.MediaCodecInfo;
import android.media.MediaCodecList;
import android.media.MediaExtractor;
import android.media.MediaFormat;
import android.media.MediaMetadataRetriever;
import android.os.Build;
import android.view.Surface;

import com.glassprolauncher.web.Limits;

import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;

/**
 * Checks a video for the background before it is used: format, size, length and HDR from the file,
 * then a real decoding test of its first seconds on this TV's hardware decoder. What a decoder
 * claims it can do is often wrong on cheap boxes; this measures what it actually does with this video.
 * Runs in the :web process, so a decoder that crashes takes only the phone page's server with it.
 */
final class VideoCheck {

    /** Why a video was refused (the phone page shows the matching message), or OK. */
    enum Verdict { OK, NOT_VIDEO, FORMAT, TOO_BIG, TOO_LONG, HDR, NO_DECODER, TOO_SLOW }

    static final class Result {
        Verdict verdict;
        int width, height;
        long durationUs;
        float frameRate, decodeFps;
        String mime = "";

        Result(Verdict v) {
            verdict = v;
        }
    }

    static final long TEST_MEDIA_US = 5_000_000L;
    static final long TEST_TIMEOUT_MS = 25_000;
    /** The decoder must manage at least this share of the video's own frame rate. */
    static final float MIN_SPEED = 0.95f;

    static Result check(File video, Limits limits) {
        MediaExtractor ex = new MediaExtractor();
        try {
            ex.setDataSource(video.getPath());
            int track = -1;
            MediaFormat format = null;
            for (int i = 0; i < ex.getTrackCount(); i++) {
                MediaFormat f = ex.getTrackFormat(i);
                String mime = f.getString(MediaFormat.KEY_MIME);
                if (mime != null && mime.startsWith("video/")) {
                    track = i;
                    format = f;
                    break;
                }
            }
            if (format == null) return new Result(Verdict.NOT_VIDEO);
            Result r = new Result(Verdict.OK);
            r.mime = format.getString(MediaFormat.KEY_MIME);
            r.width = format.containsKey(MediaFormat.KEY_WIDTH) ? format.getInteger(MediaFormat.KEY_WIDTH) : 0;
            r.height = format.containsKey(MediaFormat.KEY_HEIGHT) ? format.getInteger(MediaFormat.KEY_HEIGHT) : 0;
            r.durationUs = format.containsKey(MediaFormat.KEY_DURATION) ? format.getLong(MediaFormat.KEY_DURATION) : 0;
            if (r.durationUs <= 0) r.durationUs = containerDurationUs(video); // some recorders leave the track's empty
            r.frameRate = format.containsKey(MediaFormat.KEY_FRAME_RATE) ? frameRate(format) : 30f;
            boolean avc = MediaFormat.MIMETYPE_VIDEO_AVC.equals(r.mime);
            boolean hevc = MediaFormat.MIMETYPE_VIDEO_HEVC.equals(r.mime);
            if (!avc && !(hevc && limits.hevc)) return verdict(r, Verdict.FORMAT);
            if (!limits.videoSizeOk(r.width, r.height)) return verdict(r, Verdict.TOO_BIG);
            if (r.durationUs <= 0 || r.durationUs > limits.videoSeconds * 1_000_000L + 500_000L) return verdict(r, Verdict.TOO_LONG);
            if (isHdr(format)) return verdict(r, Verdict.HDR);
            String decoder = hardwareDecoder(format);
            if (decoder == null) return verdict(r, Verdict.NO_DECODER);
            ex.selectTrack(track);
            float fps = decodeTest(ex, format, decoder, r.durationUs);
            r.decodeFps = fps;
            if (fps < r.frameRate * MIN_SPEED) return verdict(r, Verdict.TOO_SLOW);
            return r;
        } catch (IOException | RuntimeException e) {
            return new Result(Verdict.NOT_VIDEO);
        } finally {
            ex.release();
        }
    }

    private static Result verdict(Result r, Verdict v) {
        r.verdict = v;
        return r;
    }

    private static float frameRate(MediaFormat f) {
        try {
            return f.getInteger(MediaFormat.KEY_FRAME_RATE);
        } catch (ClassCastException e) {
            return f.getFloat(MediaFormat.KEY_FRAME_RATE);
        }
    }

    /** PQ (HDR10) or HLG: shown on the normal-range home screen it would look washed out. */
    private static boolean isHdr(MediaFormat f) {
        if (!f.containsKey(MediaFormat.KEY_COLOR_TRANSFER)) return false;
        int transfer = f.getInteger(MediaFormat.KEY_COLOR_TRANSFER);
        return transfer == MediaFormat.COLOR_TRANSFER_ST2084 || transfer == MediaFormat.COLOR_TRANSFER_HLG;
    }

    private static String hardwareDecoder(MediaFormat format) {
        String mime = format.getString(MediaFormat.KEY_MIME);
        for (MediaCodecInfo info : new MediaCodecList(MediaCodecList.REGULAR_CODECS).getCodecInfos()) {
            if (info.isEncoder() || DeviceTier.isSoftware(info.getName())) continue;
            for (String type : info.getSupportedTypes()) {
                if (!type.equalsIgnoreCase(mime)) continue;
                MediaCodecInfo.VideoCapabilities v = info.getCapabilitiesForType(type).getVideoCapabilities();
                int w = format.containsKey(MediaFormat.KEY_WIDTH) ? format.getInteger(MediaFormat.KEY_WIDTH) : 0;
                int h = format.containsKey(MediaFormat.KEY_HEIGHT) ? format.getInteger(MediaFormat.KEY_HEIGHT) : 0;
                if (v == null || v.isSizeSupported(w, h)) return info.getName();
            }
        }
        return null;
    }

    /**
     * Decodes up to TEST_MEDIA_US of the video as fast as the decoder goes, into a surface that is
     * never shown (as playback would, without drawing). Returns frames decoded per second of wall time.
     */
    /** The file's own length (the container's), or 0 if it doesn't say. */
    private static long containerDurationUs(File video) {
        android.media.MediaMetadataRetriever mmr = new android.media.MediaMetadataRetriever();
        try {
            mmr.setDataSource(video.getPath());
            String ms = mmr.extractMetadata(android.media.MediaMetadataRetriever.METADATA_KEY_DURATION);
            return ms == null ? 0 : Long.parseLong(ms.trim()) * 1000L;
        } catch (RuntimeException e) {
            return 0;
        } finally {
            try {
                mmr.release();
            } catch (Exception ignored) {
            }
        }
    }

    private static float decodeTest(MediaExtractor ex, MediaFormat format, String decoderName, long durationUs) throws IOException {
        SurfaceTexture texture = Build.VERSION.SDK_INT >= 26 ? new SurfaceTexture(false) : new SurfaceTexture(0);
        Surface surface = new Surface(texture);
        MediaCodec codec = MediaCodec.createByCodecName(decoderName);
        long limitUs = Math.min(TEST_MEDIA_US, durationUs);
        int frames = 0;
        long start = System.nanoTime();
        try {
            codec.configure(format, surface, null, 0);
            codec.start();
            MediaCodec.BufferInfo info = new MediaCodec.BufferInfo();
            boolean inputDone = false;
            while (true) {
                if ((System.nanoTime() - start) / 1_000_000 > TEST_TIMEOUT_MS) break;
                if (!inputDone) {
                    int in = codec.dequeueInputBuffer(10_000);
                    if (in >= 0) {
                        ByteBuffer buf = codec.getInputBuffer(in);
                        int size = buf == null ? -1 : ex.readSampleData(buf, 0);
                        long t = ex.getSampleTime();
                        if (size < 0 || t > limitUs) {
                            codec.queueInputBuffer(in, 0, 0, 0, MediaCodec.BUFFER_FLAG_END_OF_STREAM);
                            inputDone = true;
                        } else {
                            codec.queueInputBuffer(in, 0, size, t, 0);
                            ex.advance();
                        }
                    }
                }
                int out = codec.dequeueOutputBuffer(info, 10_000);
                if (out >= 0) {
                    boolean end = (info.flags & MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0;
                    if (info.size > 0 || !end) frames++;
                    codec.releaseOutputBuffer(out, false);
                    if (end) break;
                }
            }
        } finally {
            try {
                codec.stop();
            } catch (RuntimeException ignored) {
            }
            codec.release();
            surface.release();
            texture.release();
        }
        double seconds = Math.max(0.001, (System.nanoTime() - start) / 1e9);
        return (float) (frames / seconds);
    }

    /** The video's first frame as a picture (the frosted-glass still and the loading picture). */
    static boolean saveFirstFrame(File video, File out, int maxWidth) {
        MediaMetadataRetriever r = new MediaMetadataRetriever();
        try {
            r.setDataSource(video.getPath());
            Bitmap frame = null;
            if (android.os.Build.VERSION.SDK_INT >= 27) {
                // Decoded straight at the size we keep: a 4K frame at full size is 33 MB, which on a
                // busy TV was enough for the low-memory killer to take the phone page's process
                int vw = parse(r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH));
                int vh = parse(r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT));
                String rot = r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_ROTATION);
                if ("90".equals(rot) || "270".equals(rot)) { int t = vw; vw = vh; vh = t; }
                if (vw > maxWidth && vh > 0) {
                    frame = r.getScaledFrameAtTime(0, MediaMetadataRetriever.OPTION_CLOSEST_SYNC,
                            maxWidth, Math.max(1, Math.round(vh * (float) maxWidth / vw)));
                }
            }
            if (frame == null) frame = r.getFrameAtTime(0, MediaMetadataRetriever.OPTION_CLOSEST_SYNC);
            if (frame == null) return false;
            if (frame.getWidth() > maxWidth) {
                Bitmap scaled = Bitmap.createScaledBitmap(frame, maxWidth,
                        Math.max(1, Math.round(frame.getHeight() * (float) maxWidth / frame.getWidth())), true);
                if (scaled != frame) frame.recycle();
                frame = scaled;
            }
            Bitmap f = frame;
            try {
                Store.write(out, os -> f.compress(Bitmap.CompressFormat.JPEG, 90, os));
            } finally {
                f.recycle();
            }
            return true;
        } catch (IOException | RuntimeException | OutOfMemoryError e) {
            return false;
        } finally {
            try {
                r.release();
            } catch (Exception ignored) {
            }
        }
    }

    private static int parse(String s) {
        try {
            return s == null ? 0 : Integer.parseInt(s.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private VideoCheck() {}
}
