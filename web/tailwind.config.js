/** @type {import('tailwindcss').Config} */
export default {
  content: ['./index.html', './src/**/*.{js,jsx}'],
  theme: {
    extend: {
      colors: {
        cream: '#FFF9F2',
        blush: '#FFF1EB',
        lavender: '#F3F0FF',
        'pastel-lavender': '#E7E5FF',
        'pastel-peach': '#FFE5DF',
        'pastel-mint': '#D9FAEC',
        'pastel-butter': '#FFF3CC',
        'pastel-sky': '#DDF6FF',
        'pastel-pink': '#FFE1EF',
        'poppy-indigo': '#5E5CE6',
        'poppy-coral': '#FF6B6B',
        'poppy-mint': '#0FA974',
        'butter-yellow': '#FFC845',
        'sky-blue': '#2EB7E5',
        'cotton-pink': '#F45B9E',
        'ink-primary': '#1E1B3A',
        'ink-secondary': '#4F4A6E',
        'ink-amber': '#422D00',
        'ink-coral': '#47161B',
        'ink-mint': '#083827',
        'ink-sky': '#093647',
        'ink-pink': '#4A102B',
        'soft-outline': '#E5DDF5',
      },
      fontFamily: {
        display: ['"Fredoka"', 'system-ui', 'sans-serif'],
        sans: ['"Plus Jakarta Sans"', 'system-ui', 'sans-serif'],
      },
      borderRadius: {
        '2xl': '1.25rem',
        '3xl': '1.625rem',
        '4xl': '2rem',
      },
    },
  },
  plugins: [],
};
