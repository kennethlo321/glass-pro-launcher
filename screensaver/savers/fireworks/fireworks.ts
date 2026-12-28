// Changed for Glass Pro Launcher: no sound, no mouse, no resizing
import { Explosion } from './explosion.js'
import { floor, randomFloat, randomInt } from './helpers.js'
import { Options } from './options.js'
import { RequestAnimationFrame } from './raf.js'
import { Trace } from './trace.js'
import type { FireworksOptions, FireworksTypes } from './types.js'

export class Fireworks {
  private target: Element | HTMLCanvasElement
  private container: Element
  private canvas: HTMLCanvasElement
  private ctx: CanvasRenderingContext2D
  private width: number
  private height: number
  private traces: Trace[] = []
  private explosions: Explosion[] = []
  private waitStopRaf: (() => void) | null
  private running = false

  private readonly opts: Options
  private readonly raf: RequestAnimationFrame

  constructor(
    container: Element | HTMLCanvasElement,
    options: FireworksOptions = {}
  ) {
    this.target = container
    this.container = container

    this.opts = new Options()

    this.createCanvas(this.target)
    this.updateOptions(options)

    this.raf = new RequestAnimationFrame(this.opts, this.render.bind(this))
  }

  get isRunning(): boolean {
    return this.running
  }

  get currentOptions(): Options {
    return this.opts
  }

  start(): void {
    if (this.running) return

    if (!this.canvas.isConnected) {
      this.createCanvas(this.target)
    }

    this.running = true
    this.raf.mount()
  }

  stop(dispose = false): void {
    if (!this.running) return

    this.running = false
    this.raf.unmount()
    this.clear()

    if (dispose) {
      this.canvas.remove()
    }
  }

  async waitStop(dispose?: boolean): Promise<void> {
    if (!this.running) return

    return new Promise<void>((resolve) => {
      this.waitStopRaf = () => {
        if (!this.waitStopRaf) return
        requestAnimationFrame(this.waitStopRaf)
        if (!this.traces.length && !this.explosions.length) {
          this.waitStopRaf = null
          this.stop(dispose)
          resolve()
        }
      }

      this.waitStopRaf()
    })
  }

  pause(): void {
    this.running = !this.running
    if (this.running) {
      this.raf.mount()
    } else {
      this.raf.unmount()
    }
  }

  clear(): void {
    if (!this.ctx) return

    this.traces = []
    this.explosions = []
    this.ctx.clearRect(0, 0, this.width, this.height)
  }

  launch(count = 1): void {
    for (let i = 0; i < count; i++) {
      this.createTrace()
    }

    if (!this.waitStopRaf) {
      this.start()
      this.waitStop()
    }
  }

  updateOptions(options: FireworksOptions): void {
    this.opts.update(options)
  }

  updateSize({
    width = this.container.clientWidth,
    height = this.container.clientHeight
  }: Partial<FireworksTypes.Sizes> = {}): void {
    this.width = width
    this.height = height

    this.canvas.width = width
    this.canvas.height = height

    this.updateBoundaries({
      ...this.opts.boundaries,
      width,
      height
    })
  }

  updateBoundaries(boundaries: Partial<FireworksTypes.Boundaries>): void {
    this.updateOptions({ boundaries })
  }

  private createCanvas(el: Element | HTMLCanvasElement): void {
    if (el instanceof HTMLCanvasElement) {
      if (!el.isConnected) {
        document.body.append(el)
      }

      this.canvas = el
    } else {
      this.canvas = document.createElement('canvas')
      this.container.append(this.canvas)
    }

    this.ctx = this.canvas.getContext('2d')!
    this.updateSize()
  }

  private render(): void {
    if (!this.ctx || !this.running) return

    const { opacity, lineStyle, lineWidth } = this.opts
    this.ctx.globalCompositeOperation = 'destination-out'
    this.ctx.fillStyle = `rgba(0, 0, 0, ${opacity})`
    this.ctx.fillRect(0, 0, this.width, this.height)
    this.ctx.globalCompositeOperation = 'lighter'
    this.ctx.lineCap = lineStyle
    this.ctx.lineJoin = 'round'
    this.ctx.lineWidth = randomFloat(lineWidth.trace.min, lineWidth.trace.max)

    this.initTrace()
    this.drawTrace()
    this.drawExplosion()
  }

  private createTrace(): void {
    const {
      hue,
      rocketsPoint,
      boundaries,
      traceLength,
      traceSpeed,
      acceleration
    } = this.opts

    this.traces.push(
      new Trace({
        x: (this.width * randomInt(rocketsPoint.min, rocketsPoint.max)) / 100,
        y: this.height,
        dx:
          randomInt(boundaries.x, boundaries.width - boundaries.x * 2),
        dy:
          randomInt(boundaries.y, boundaries.height * 0.5),
        ctx: this.ctx,
        hue: randomInt(hue.min, hue.max),
        speed: traceSpeed,
        acceleration,
        traceLength: floor(traceLength)
      })
    )
  }

  private initTrace(): void {
    if (this.waitStopRaf) return

    const { delay } = this.opts
    if (this.raf.tick > randomInt(delay.min, delay.max)) {
      this.createTrace()
      this.raf.tick = 0
    }
  }

  private drawTrace(): void {
    let traceLength = this.traces.length
    while (traceLength--) {
      this.traces[traceLength]!.draw()
      this.traces[traceLength]!.update((x: number, y: number, hue: number) => {
        this.initExplosion(x, y, hue)
        this.traces.splice(traceLength, 1)
      })
    }
  }

  private initExplosion(x: number, y: number, hue: number): void {
    const {
      particles,
      flickering,
      lineWidth,
      explosion,
      brightness,
      friction,
      gravity,
      decay
    } = this.opts

    let particlesLength = floor(particles)
    while (particlesLength--) {
      this.explosions.push(
        new Explosion({
          x,
          y,
          ctx: this.ctx,
          hue,
          friction,
          gravity,
          flickering: randomInt(0, 100) <= flickering,
          lineWidth: randomFloat(
            lineWidth.explosion.min,
            lineWidth.explosion.max
          ),
          explosionLength: floor(explosion),
          brightness,
          decay
        })
      )
    }
  }

  private drawExplosion(): void {
    let length = this.explosions.length
    while (length--) {
      this.explosions[length]!.draw()
      this.explosions[length]!.update(() => {
        this.explosions.splice(length, 1)
      })
    }
  }
}
