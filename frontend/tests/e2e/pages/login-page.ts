import { expect, type Locator, type Page } from '@playwright/test'

export class LoginPage {
  constructor(private readonly page: Page) {}

  welcomeHeading(): Locator {
    return this.page.getByRole('heading', { name: '欢迎回来' })
  }

  loginButton(): Locator {
    return this.page.getByRole('button', { name: '登录' })
  }

  async goto() {
    await this.page.goto('/login')
  }

  async expectLoaded() {
    await expect(this.page).toHaveTitle(/校园实验室设备预约系统/)
    await expect(this.welcomeHeading()).toBeVisible()
    await expect(this.loginButton()).toBeVisible()
  }
}
