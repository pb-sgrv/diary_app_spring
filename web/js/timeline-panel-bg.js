const canvas = document.querySelector("canvas")
let requestId = null

const getHeight = () => canvas?.offsetHeight ?? 0
const getWidth = () => canvas?.offsetWidth ?? 0
let elapsedTime = 0

const getRandomInteger = (min, max) => {
    return Math.round(Math.random() * (max - min) + min);
};

class Star {
  constructor() {
    this.startPosition = {
      x: Math.random() * getWidth(),
      y: Math.random() * getHeight()
    }
    this.position = { ...this.startPosition }
    this.distance = Math.sqrt(
      Math.pow(this.position.x - getWidth() / 2, 2) +
        Math.pow(this.position.y - (getHeight() / 2 + 100), 2)
    )
    this.size = Math.random() * (1.5 - 0.1) + 0.1
    this.angle = (Math.atan2(this.position.y, this.position.x) * 180) / Math.PI
    this.color = "#fff"
  }
}

class ShootingStar {
  #getStartPosition() {
    const sides = ["left", "top", "right"]
    const side = sides[getRandomInteger(0, 2)]
    switch (side) {
      case "left": {
        return {
          x: 0,
          y: getRandomInteger(0, getHeight())
        }
      }
      case "top": {
        return {
          x: getRandomInteger(0, getWidth()),
          y: 0
        }
      }
      case "right": {
        return {
          x: getWidth(),
          y: getRandomInteger(0, getHeight())
        }
      }
      default: {
        return {
          x: getRandomInteger(0, getWidth()),
          y: 0
        }
      }
    }
  }

  constructor() {
    this.position = this.#getStartPosition()
    this.timeToBurn = getRandomInteger(500, 1000)
    this.burningTime = getRandomInteger(800, 1500)
    this.angle = getRandomInteger(40, 140)
    this.isSetTimeToBurnTimestamp = false
    this.timeToBurnTimestamp = 0
    this.isSetBurningTimeTimestamp = false
    this.burningTimeTimestamp = 0
    this.burningStartPosition = {
      x: 0,
      y: 0
    }
    this.isBurning = false
    this.isBurned = false
    this.speed = 1
    this.size = 2
    this.color = "#fff"
    this.starAlpha = 1
    this.trailAlpha = 1
    this.timeToFadeOut = this.burningTime / 1.1
  }
}
const getStars = amount => {
  const stars = []
  for (let i = 0; i < amount; i++) {
    stars.push(new Star())
  }
  return stars
}

const update = (
  time,
  stars,
  starsAmount,
  shootingStars,
  canvas,
  ctx,
  skyX,
  skyY
) => {
  if (time - elapsedTime >= 10000) {
    elapsedTime = time
    shootingStars.push(new ShootingStar())
  }

  ctx.beginPath()
  ctx.fillStyle = getBackground() ?? "black"
  ctx.rect(0, 0, canvas.width, canvas.height)
  ctx.fill()

  let newShootingStars = []
  if (shootingStars.length > 0) {
    newShootingStars = shootingStars.filter(
      shootingStar => shootingStar.isBurned === false
    )
    newShootingStars.forEach(shootingStar => {
      if (shootingStar.isSetTimeToBurnTimestamp === false) {
        shootingStar.timeToBurnTimestamp = time
        shootingStar.isSetTimeToBurnTimestamp = true
      }

      if (
        time - shootingStar.timeToBurnTimestamp >= shootingStar.timeToBurn &&
        shootingStar.isBurning === false
      ) {
        shootingStar.isBurning = true
      }

      if (
        shootingStar.isSetBurningTimeTimestamp === false &&
        shootingStar.isBurning === true
      ) {
        shootingStar.burningTimeTimestamp = time
        shootingStar.isSetBurningTimeTimestamp = true
        shootingStar.burningStartPosition = { ...shootingStar.position }
      }

      if (shootingStar.isBurning && shootingStar.isBurned !== true) {
        if (
          time - shootingStar.burningTimeTimestamp >=
          shootingStar.burningTime / 1.8
        ) {
          if (shootingStar.starAlpha - 0.1 < 0) shootingStar.starAlpha = 0
          shootingStar.starAlpha -= 0.1
          shootingStar.color = `rgba(255, 255, 255, ${shootingStar.starAlpha})`
        }

        if (
          time - shootingStar.burningTimeTimestamp >=
          shootingStar.burningTime
        ) {
          shootingStar.isBurned = true
        }
        shootingStar.size += 0.005
        const shootingStarTrail = ctx.createLinearGradient(
          shootingStar.burningStartPosition.x,
          shootingStar.burningStartPosition.y,
          shootingStar.position.x + shootingStar.size / 2,
          shootingStar.position.y + shootingStar.size / 2
        )
        if (
          time - shootingStar.burningTimeTimestamp >=
          shootingStar.timeToFadeOut
        ) {
          if (shootingStar.trailAlpha - 0.05 < 0) shootingStar.trailAlpha = 0
          shootingStar.trailAlpha -= 0.05
        }
        shootingStarTrail.addColorStop(0, "rgba(255, 255, 255, 0)")
        shootingStarTrail.addColorStop(
          1,
          `rgba(255, 255, 255, ${shootingStar.trailAlpha})`
        )
        ctx.beginPath()
        ctx.moveTo(
          shootingStar.burningStartPosition.x,
          shootingStar.burningStartPosition.y
        )
        ctx.lineTo(
          shootingStar.position.x + shootingStar.size / 2,
          shootingStar.position.y + shootingStar.size / 2
        )
        ctx.strokeStyle = shootingStarTrail
        ctx.stroke()
      }

      const angle = (shootingStar.angle * Math.PI) / 180;
      const dx = Math.cos(shootingStar.angle) * shootingStar.speed
      const dy = Math.sin(shootingStar.angle) * shootingStar.speed
      shootingStar.position.x += dx
      shootingStar.position.y += dy
      ctx.fillStyle = shootingStar.color
      ctx.fillRect(
        shootingStar.position.x,
        shootingStar.position.y,
        shootingStar.size,
        shootingStar.size
      )
    })
  }

  ctx.beginPath()
  ctx.fillStyle = "#fff"
  for (let i = 0; i < starsAmount; i++) {
    stars[i].x = skyX + stars[i].distance * Math.sin(stars[i].angle)
    stars[i].y = skyY + stars[i].distance * Math.cos(stars[i].angle)
    stars[i].angle += 0.00002
    if (
      stars[i].x > 0 &&
      stars[i].x <= canvas.width &&
      stars[i].y > 0 &&
      stars[i].y <= canvas.height
    ) {
      ctx.rect(stars[i].x, stars[i].y, stars[i].size, stars[i].size)
    }
  }
  ctx.fill()
  requestId = requestAnimationFrame(time =>
    update(time, stars, starsAmount, newShootingStars, canvas, ctx, skyX, skyY)
  )
}

const getBackground = () => {
  if (!canvas) return;
  const ctx = canvas.getContext("2d")
  if (!ctx) return

  const bg = ctx.createRadialGradient(
    canvas.width / 2,
    canvas.height * 2.5,
    canvas.height,
    canvas.width / 2,
    canvas.height * 2.5,
    canvas.height * 4
  )
  bg.addColorStop(0, "#3e6db3")
  bg.addColorStop(0.4, "	#0d1b3b")
  bg.addColorStop(0.6, "#030314")

  return bg
}

const skyX = canvas.offsetWidth / 2
const skyY = canvas.offsetHeight / 3
const starsAmount = 600

const ctx = canvas.getContext("2d")

ctx.canvas.width = canvas.offsetWidth
ctx.canvas.height = canvas.offsetHeight

const stars = getStars(starsAmount)
const shootingStars = []

requestId = requestAnimationFrame(time =>
  update(time, stars, starsAmount, shootingStars, canvas, ctx, skyX, skyY)
)
