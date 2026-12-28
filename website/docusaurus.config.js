// @ts-check

/** @type {import('@docusaurus/types').Config} */
const config = {
  title: 'EasyLink',
  tagline: 'Сервис сокращения ссылок',
  url: 'https://neko33636.github.io',
  baseUrl: '/url-shortener/',
  organizationName: 'neko33636',
  projectName: 'url-shortener',
  onBrokenLinks: 'throw',
  i18n: {
    defaultLocale: 'ru',
    locales: ['ru'],
  },
  presets: [
    [
      'classic',
      {
        docs: {
          sidebarPath: './sidebars.js',
          routeBasePath: '/',
        },
        blog: false,
        theme: {
          customCss: './src/css/custom.css',
        },
      },
    ],
  ],
  themeConfig: {
    navbar: {
      title: 'EasyLink',
      items: [
        {
          type: 'docSidebar',
          sidebarId: 'docs',
          position: 'left',
          label: 'Документация',
        },
        {
          href: 'https://github.com/neko33636/url-shortener',
          label: 'GitHub',
          position: 'right',
        },
      ],
    },
    footer: {
      style: 'dark',
      copyright: 'EasyLink. Документация собрана Docusaurus.',
    },
  },
};

module.exports = config;
