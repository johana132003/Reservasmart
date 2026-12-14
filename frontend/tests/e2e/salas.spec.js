import { test, expect } from '@playwright/test'
import { abrirModulo, nombreUnico } from './helpers'

test('crea una sala y muestra validaciones locales', async ({ page }, testInfo) => {
  await page.goto('/')
  await abrirModulo(page, 'Salas')

  await page.getByRole('button', { name: 'Nueva sala' }).click()
  const dialogo = page.getByRole('dialog', { name: 'Nueva sala' })
  await dialogo.getByRole('button', { name: 'Crear sala', exact: true }).click()
  await expect(dialogo.getByText('Escribe un nombre para la sala.')).toBeVisible()
  await expect(dialogo.getByText('La capacidad debe ser un número entero mayor que cero.')).toBeVisible()

  const nombre = nombreUnico('Sala E2E', testInfo.project.name)
  await dialogo.getByLabel('Nombre de la sala').fill(nombre)
  await dialogo.getByLabel('Capacidad (personas)').fill('5')
  await dialogo.getByRole('button', { name: 'Crear sala', exact: true }).click()

  await expect(page.getByRole('status').filter({ hasText: 'Sala creada correctamente.' })).toBeVisible()
  const fila = page.getByRole('row').filter({ hasText: nombre })
  await expect(fila).toBeVisible()
  await expect(fila.getByText('5 personas', { exact: true })).toBeVisible()
})
