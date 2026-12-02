import { expect, test } from '@playwright/test'
import AxeBuilder from '@axe-core/playwright'

async function signIn(page: import('@playwright/test').Page, token: string) {
  await page.getByLabel('Workshop token').fill(token)
  await page.getByRole('button', { name: 'Enter workspace' }).click()
}

test('real reconciliation, filters and record details', async ({ page }) => {
  await page.goto('/')
  await signIn(page, 'workshop-token-a')
  await page.getByRole('button', { name: 'Run reconciliation' }).click()
  await expect(page.getByText('COMPLETED')).toBeVisible()
  await expect(page.getByText('PAY-102')).toBeVisible()
  await page.getByRole('button', { name: 'Expand PAY-102' }).click()
  await expect(page.getByText('$75.00').first()).toBeVisible()
  await expect(page.getByText('$70.00').first()).toBeVisible()
  await page.getByRole('button', { name: /Needs attention/ }).click()
  await expect(page.getByText('PAY-101')).not.toBeVisible()
  await expect(page.getByText('Showing 4 of 5 records')).toBeVisible()
  expect((await new AxeBuilder({ page }).analyze()).violations).toEqual([])
})

test('invalid token and duplicate batch do not show success', async ({ page }) => {
  await page.goto('/')
  expect((await new AxeBuilder({ page }).analyze()).violations).toEqual([])
  await signIn(page, 'wrong-token')
  await expect(page.getByRole('alert')).toContainText('invalid')
  await signIn(page, 'workshop-token-a')
  await page.getByLabel(/batch-duplicates/).check()
  await page.getByRole('button', { name: 'Run reconciliation' }).click()
  await expect(page.getByRole('alert')).toContainText('No run was created')
  await expect(page.getByText('COMPLETED')).not.toBeVisible()
  expect((await new AxeBuilder({ page }).analyze()).violations).toEqual([])
})

test('a failed request does not leave a previous run presented as the new result', async ({ page }) => {
  await page.goto('/')
  await signIn(page, 'workshop-token-a')
  await page.getByRole('button', { name: 'Run reconciliation' }).click()
  await expect(page.getByText('COMPLETED')).toBeVisible()
  await page.route('**/api/reconciliation-runs', (route) => route.abort())
  await page.getByRole('button', { name: 'Run reconciliation' }).click()
  await expect(page.getByRole('alert')).toContainText('may have been created')
  await expect(page.getByText('COMPLETED')).not.toBeVisible()
  await expect(page.getByText('PAY-101')).not.toBeVisible()
  await expect(page).not.toHaveURL(/run=/)
})

test('a different merchant cannot open a run and tokens are not stored', async ({ page }) => {
  await page.goto('/')
  await signIn(page, 'workshop-token-a')
  await page.getByRole('button', { name: 'Run reconciliation' }).click()
  await expect(page.getByText('PAY-101')).toBeVisible()
  await expect(page).toHaveURL(/run=run-/)
  await page.getByRole('button', { name: 'Sign out' }).click()
  await signIn(page, 'workshop-token-b')
  await expect(page.getByRole('alert')).toContainText('Run not found')
  await expect(page.getByText('PAY-101')).not.toBeVisible()
  expect(await page.evaluate(() => [localStorage.length, sessionStorage.length])).toEqual([0, 0])
})

test('mobile layout and keyboard-only sign in', async ({ page }) => {
  await page.setViewportSize({ width: 375, height: 812 })
  await page.goto('/')
  await page.keyboard.press('Tab')
  await page.keyboard.press('Tab')
  await expect(page.getByLabel('Workshop token')).toBeFocused()
  await page.keyboard.type('workshop-token-a')
  await page.keyboard.press('Tab')
  await page.keyboard.press('Tab')
  await page.keyboard.press('Enter')
  await expect(page.getByRole('heading', { name: /reconciliation overview/i })).toBeVisible()
  expect((await new AxeBuilder({ page }).analyze()).violations).toEqual([])
  expect(await page.evaluate(() => document.documentElement.scrollWidth <= window.innerWidth)).toBe(true)
})
