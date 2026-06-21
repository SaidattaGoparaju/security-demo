import { createTheme } from '@mui/material/styles';

export const appTheme = createTheme({
  palette: {
    mode: 'dark',
    primary: {
      main: '#7ba8ff',
    },
    secondary: {
      main: '#d1883f',
      light: '#f0b77d',
    },
    success: {
      main: '#6cc08f',
    },
    warning: {
      main: '#f2be64',
    },
    error: {
      main: '#eb6a6a',
    },
    background: {
      default: '#0f1116',
      paper: '#171b24',
    },
    text: {
      primary: '#f5efe7',
      secondary: '#b7c0d4',
    },
    divider: 'rgba(143, 161, 194, 0.18)',
  },
  shape: {
    borderRadius: 18,
  },
  typography: {
    fontFamily: '"Avenir Next", "Segoe UI Variable", "Segoe UI", sans-serif',
    h2: {
      fontSize: 'clamp(2.1rem, 4vw, 3.6rem)',
      fontWeight: 700,
      lineHeight: 1.1,
      letterSpacing: '-0.04em',
    },
    h4: {
      fontWeight: 650,
      letterSpacing: '-0.03em',
    },
    h6: {
      fontWeight: 700,
    },
    body1: {
      lineHeight: 1.75,
    },
    body2: {
      lineHeight: 1.7,
    },
    button: {
      textTransform: 'none',
      fontWeight: 600,
    },
  },
  components: {
    MuiButton: {
      styleOverrides: {
        root: {
          borderRadius: 999,
          paddingInline: 22,
          minHeight: 46,
        },
      },
    },
    MuiChip: {
      styleOverrides: {
        root: {
          borderRadius: 999,
        },
      },
    },
    MuiTab: {
      styleOverrides: {
        root: {
          minHeight: 44,
          borderRadius: 999,
        },
      },
    },
    MuiTabs: {
      styleOverrides: {
        indicator: {
          height: '100%',
          borderRadius: 999,
          background: 'linear-gradient(90deg, rgba(123, 168, 255, 0.22), rgba(209, 136, 63, 0.22))',
          zIndex: -1,
        },
        flexContainer: {
          gap: 8,
        },
      },
    },
    MuiTextField: {
      defaultProps: {
        variant: 'outlined',
      },
    },
  },
});