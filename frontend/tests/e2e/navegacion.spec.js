import { test, expect } from '@playwright/test'
import { abrirModulo } from './helpers'

test('navega entre los cuatro módulos mediante el menú', async ({ page }) => {
  await page.goto('/')
  await expect(page.getByRole('heading', { name: 'Dashboard', exact: true })).toBeVisible()

  await abrirModulo(page, 'Salas')
  await expect(page.getByRole('heading', { name: 'Salas', exact: true })).toBeVisible()

  await abrirModulo(page, 'Disponibilidad')
  await expect(page.getByRole('heading', { name: 'Disponibilidad', exact: true })).toBeVisible()

  await abrirModulo(page, 'Reservas')
  await expect(page.getByRole('heading', { name: 'Reservas', exact: true })).toBeVisible()

  await abrirModulo(page, 'Dashboard')
  await expect(page.getByRole('heading', { name: 'Dashboard', exact: true })).toBeVisible()
})
