/** @type {import('tailwindcss').Config} */
export default {
  content: [
    './index.html',
    './src/**/*.{ts,tsx}',
  ],
  theme: {
    extend: {
      colors: {
        darkbg: '#0b0b10',
        darkpanel: '#14141b',
        accent: '#7c3aed',
      }
    },
  },
  plugins: [],
}