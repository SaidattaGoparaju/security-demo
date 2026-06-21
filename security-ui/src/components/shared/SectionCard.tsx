import { Card, CardContent, styled } from '@mui/material';

export const SectionCard = styled(Card)(({ theme }) => ({
  position: 'relative',
  overflow: 'hidden',
  borderRadius: 28,
  border: `1px solid ${theme.palette.divider}`,
  background: 'linear-gradient(180deg, rgba(24, 30, 41, 0.96), rgba(15, 18, 27, 0.92))',
  boxShadow: '0 24px 80px rgba(5, 9, 18, 0.34)',
  backdropFilter: 'blur(16px)',
}));

export const SectionBody = styled(CardContent)({
  padding: 28,
  '&:last-child': {
    paddingBottom: 28,
  },
});