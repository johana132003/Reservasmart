import { expect } from '@playwright/test'

export function fechaFutura(dias = 2) {
  const fecha = new Date()
  fecha.setUTCDate(fecha.getUTCDate() + dias)
  return fecha.toISOString().slice(0, 10)
}

export function nombreUnico(prefijo, projectName) {
  return `${prefijo}-${projectName}-${Date.now()}`
}

export async function abrirModulo(page, nombre) {
  const ancho = page.viewportSize()?.width ?? 1280
  if (ancho < 700) {
    await page.getByRole('button', { name: 'Abrir menú' }).click()
  }
  await page.getByRole('link', { name: nombre, exact: true }).click()
  await expect(page).toHaveURL(new RegExp(`/${nombre === 'Dashboard' ? '' : nombre.toLowerCase()}$`))
}
