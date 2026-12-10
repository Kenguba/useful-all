# cloudflare_temp_email

This template should help get you started developing with Vue 3 in Vite.

## Recommended IDE Setup

[VSCode](https://code.visualstudio.com/) + [Volar](https://marketplace.visualstudio.com/items?itemName=Vue.volar) (and disable Vetur) + [TypeScript Vue Plugin (Volar)](https://marketplace.visualstudio.com/items?itemName=Vue.vscode-typescript-vue-plugin).

## Customize configuration

See [Vite Configuration Reference](https://vitejs.dev/config/).

## Project Setup

```sh
npm install
```

### Compile and Hot-Reload for Development

```sh
npm run dev
```

### Compile and Minify for Production

```sh
npm run build
```

## mail.jpedu.asia 自动打包部署

- 本目录（`frontend/pages/mail-inbox-source/web/`）是网页邮箱前端源码，与邮箱 App `frontend/pages/mail-inbox-source/mobile/` 同归邮箱源码文件夹 `frontend/pages/mail-inbox-source/`；打包成品目录是 `frontend/pages/mail-inbox/`，不要手工改成品哈希文件。
- 源码或 `.github/workflows/build-mail-inbox.yml` 提交到 `main` 后，GitHub Actions 自动执行 `pnpm install --frozen-lockfile` 与 `pnpm run build:pages`，校验通过后把 `dist/` 同步回成品目录并派发 Pages 部署。
- `public/favicon.ico` 与 `public/logo.png` 是二进制文件，当前由流水线在打包前从成品目录回填；更换图标时须同步更新成品目录中的同名文件，或改走可提交二进制的路径。
- 部署签名：豆包 → GitHub Actions 自动打包（源码落仓与流水线由 Muse 搭建）
