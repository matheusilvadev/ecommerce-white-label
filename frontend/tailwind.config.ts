import type { Config } from 'tailwindcss'

const config: Config = {
  content: [
    './src/pages/**/*.{js,ts,jsx,tsx,mdx}',
    './src/components/**/*.{js,ts,jsx,tsx,mdx}',
    './src/app/**/*.{js,ts,jsx,tsx,mdx}',
  ],
  theme: {
    extend: {
      colors: {
        brand: {
          50:  '#EBF4FF',
          100: '#D1E8FF',
          400: '#6BA8E5',
          500: '#4A90D9',
          600: '#3A7BC8',
          700: '#2E6CB5',
        },
      },
    },
  },
  plugins: [],
}

export default config
