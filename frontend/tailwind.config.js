/** @type {import('tailwindcss').Config} */
export default {
  content: ['./index.html', './src/**/*.{js,jsx}'],
  theme: {
    extend: {
      colors: {
        navy: {
          950: '#061224',
          900: '#0B1F3A',
          800: '#102B4F',
          700: '#183C6B',
          600: '#21508C',
        },
        skyaccent: {
          50: '#F0F7FF',
          100: '#DCEEFF',
          200: '#B8DDFF',
          400: '#5AA8F5',
          500: '#3B82F6',
        },
        gold: {
          100: '#FCF4D6',
          300: '#F0CF65',
          400: '#E0B83E',
          500: '#C9A227',
          600: '#A68219',
        },
      },
      fontFamily: {
        display: ['Georgia', 'Cambria', '"Times New Roman"', 'serif'],
        sans: ['Inter', 'system-ui', '-apple-system', 'Segoe UI', 'Roboto', 'sans-serif'],
      },
      boxShadow: {
        card: '0 10px 30px -10px rgba(11, 31, 58, 0.18)',
        gold: '0 8px 24px -8px rgba(201, 162, 39, 0.45)',
      },
    },
  },
  plugins: [],
};
