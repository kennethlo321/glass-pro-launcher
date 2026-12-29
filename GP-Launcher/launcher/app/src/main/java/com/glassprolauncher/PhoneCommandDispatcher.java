package com.glassprolauncher;

import android.content.Context;
import android.content.Intent;
import android.os.Handler;

import org.json.JSONObject;

import java.io.File;
import java.util.concurrent.ExecutorService;

/**
 * Dispatches actions requested by the phone page's More tab (WebService.ACTION_DO)
 * on behalf of HomeActivity: screensaver preview, Glass updates, GitHub app subscriptions,
 * and ADB Shell setup/pairing/command execution.
 */
final class PhoneCommandDispatcher {

    interface Host {
        void checkForUpdate(boolean asked);
        void installUpdate(Updater.Release update);
        void showUpdateDot();
        void checkGitHub();
        void installGitHub(GitHubApps.Sub app);
        AdbShell adb();
        boolean isAlive();
        /** The screensaver is being downloaded (true), or that failed. */
        void saverNotice(boolean downloading);
    }

    private final Context context;
    private final Handler main;
    private final ExecutorService io;
    private final Host host;

    PhoneCommandDispatcher(Context context, Handler main, ExecutorService io, Host host) {
        this.context = context;
        this.main = main;
        this.io = io;
        this.host = host;
    }

    void dispatch(Intent intent) {
        String what = intent.getStringExtra("do");
        if (what == null) return;
        switch (what) {
            case "screensaver":
                Savers.preview(context, host::saverNotice);
                break;
            case "screensaverTry":
                Savers.trial(context);
                break;
            case "updateCheck":
                host.checkForUpdate(true);
                break;
            case "updateInstall": {
                Updater.Release update = Updater.offered(context);
                if (update != null) host.installUpdate(update);
                else host.checkForUpdate(true);
                break;
            }
            case "ghFollow": case "ghAsset": case "ghChannel": case "ghUnfollow": {
                // GitHub apps: only this process writes github.json; the phone page reads it back
                String pkg = intent.getStringExtra("pkg"), value = intent.getStringExtra("value");
                if (pkg == null) break;
                Context app = context.getApplicationContext();
                GitHubApps.net.execute(() -> {
                    if (what.equals("ghFollow") && value != null) GitHubApps.follow(app, pkg, value);
                    else if (what.equals("ghAsset") && value != null) GitHubApps.chooseAsset(app, pkg, value);
                    else if (what.equals("ghChannel") && value != null) GitHubApps.chooseChannel(app, pkg, value.equals("beta"));
                    else if (what.equals("ghUnfollow")) GitHubApps.unfollow(app, pkg);
                    main.post(host::showUpdateDot);
                });
                break;
            }
            case "ghRestore": { // from a backup
                String value = intent.getStringExtra("value");
                if (value == null) break;
                Context app = context.getApplicationContext();
                GitHubApps.net.execute(() -> {
                    GitHubApps.restore(app, value);
                    main.post(host::showUpdateDot);
                });
                break;
            }
            case "ghCheck":
                host.checkGitHub();
                break;
            case "ghInstall": {
                String pkg = intent.getStringExtra("pkg");
                if (pkg == null || io.isShutdown()) break;
                Context app = context.getApplicationContext();
                io.execute(() -> {
                    GitHubApps.Sub match = null;
                    for (GitHubApps.Sub s : GitHubApps.offered(app)) if (s.pkg.equals(pkg)) { match = s; break; }
                    GitHubApps.Sub target = match;
                    if (target != null) main.post(() -> {
                        if (host.isAlive()) host.installGitHub(target);
                    });
                });
                break;
            }
            case "adbSetup":
                host.adb().setUp(answer(intent, WebApi.ADB_SETUP_RESULT));
                break;
            case "adbPair":
                host.adb().pairAndSetUp(intent.getStringExtra("code"), intent.getIntExtra("port", -1), answer(intent, WebApi.ADB_PAIR_RESULT));
                break;
            case "hdmiTest": {
                java.util.List<HdmiInputs.Input> inputs = HdmiInputs.inputs(context);
                String id = intent.getStringExtra("id");
                if (id != null && !inputs.isEmpty()) HdmiActivity.test(context, inputs.get(0), id);
                break;
            }
            case "adbRun": {
                String id = intent.getStringExtra("id"), cmd = intent.getStringExtra("cmd");
                if (id == null || cmd == null) break;
                File out = new File(context.getFilesDir(), WebApi.ADB_RESULT);
                host.adb().askForPhone(intent.getStringExtra("phone"), cmd, no ->
                        writeResult(out, () -> new JSONObject().put("id", id).put("allowed", false).put("output", no)), () ->
                        host.adb().runForPhone(cmd, output ->
                                writeResult(out, () -> new JSONObject().put("id", id).put("allowed", true).put("output", output))));
                break;
            }
            case "debloatRun": {
                String id = intent.getStringExtra("id"), action = intent.getStringExtra("action");
                if (id == null || action == null) break;
                String[] rawPkgs = intent.getStringArrayExtra("packages");
                java.util.List<String> pkgs = rawPkgs == null ? java.util.Collections.emptyList()
                        : java.util.Arrays.asList(rawPkgs);
                File filesDir = context.getFilesDir();
                File out = new File(filesDir, WebApi.DEBLOAT_RESULT);
                int count = pkgs.size();
                if (count == 0 && (Debloat.ACTION_ENABLE.equals(action) || Debloat.ACTION_REAPPLY.equals(action))) {
                    count = Debloat.load(filesDir).disabled.size();
                }
                String prompt;
                if (Debloat.ACTION_DISABLE.equals(action)) {
                    prompt = context.getString(R.string.debloat_ask_disable, count);
                } else if (Debloat.ACTION_ENABLE.equals(action)) {
                    prompt = context.getString(R.string.debloat_ask_enable, count);
                } else if (Debloat.ACTION_REAPPLY.equals(action)) {
                    prompt = context.getString(R.string.debloat_ask_reapply, count);
                } else if (Debloat.ACTION_INSPECT_OTHER.equals(action)) {
                    prompt = context.getString(R.string.debloat_ask_inspect_other);
                } else if (Debloat.ACTION_ENABLE_OTHER.equals(action)) {
                    String targetPkg = pkgs.isEmpty() ? "" : pkgs.get(0);
                    prompt = context.getString(R.string.debloat_ask_enable_other, targetPkg);
                } else {
                    prompt = context.getString(R.string.debloat_ask_sync);
                }
                Context app = context.getApplicationContext();
                host.adb().askForPhone(intent.getStringExtra("phone"), prompt, no ->
                        writeResult(out, () -> new JSONObject().put("id", id).put("allowed", false).put("error", no)
                                .put("state", Debloat.load(filesDir).toJson())), () -> {
                    java.util.Set<String> protectedSet = Debloat.protectedPackages(app);
                    Debloat.Persistence persistence = Debloat.filePersistence(filesDir, android.os.Build.MODEL);
                    Debloat.BatchResult[] holder = new Debloat.BatchResult[1];
                    host.adb().runSessionForPhone(exec -> {
                        holder[0] = Debloat.runBatch(action, pkgs, protectedSet, exec::exec, persistence);
                    }, transportErr -> writeResult(out, () -> {
                        Debloat.BatchResult br = holder[0];
                        if (br != null) {
                            if (transportErr != null && br.error == null && br.items.isEmpty()) br.error = transportErr;
                            return br.toJson(id, true);
                        }
                        return new JSONObject().put("id", id).put("allowed", true)
                                .put("error", transportErr != null ? transportErr : Debloat.STATUS_DISCONNECTED)
                                .put("state", Debloat.load(filesDir).toJson());
                    }));
                });
                break;
            }
            default:
                break;
        }
    }

    /** Tells the phone page that asked how setup or pairing ended. */
    private AdbShell.SetupDone answer(Intent intent, String file) {
        String id = intent.getStringExtra("id");
        File out = new File(context.getFilesDir(), file);
        return (ok, message) -> {
            if (id != null) writeResult(out, () -> new JSONObject().put("id", id).put("worked", ok).put("message", message));
        };
    }

    /** The same from another of Glass's screens. */
    static void writeAnswer(Context context, String file, String id, boolean worked, String message) {
        File out = new File(context.getFilesDir(), file);
        writeResult(out, () -> new JSONObject().put("id", id).put("worked", worked).put("message", message));
    }

    /** Leaves an answer for the phone page. Not on io: it shuts down with the activity, and an answer may come after that. */
    private static void writeResult(File out, java.util.concurrent.Callable<JSONObject> answer) {
        new Thread(() -> {
            try {
                Store.writeText(out, answer.call().toString());
            } catch (Exception ignored) {
            }
        }, "glass-adb-result").start();
    }
}
