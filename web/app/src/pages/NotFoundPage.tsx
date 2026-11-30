import { PageHeader } from '@/components/PageHeader';
import { PrefetchLink } from '@/components/PrefetchLink';
import { t } from '@/i18n';

export default function NotFoundPage() {
  return (
    <>
      <PageHeader title={t('Page not found')} />
      <p className="mx-(--body-gutter) my-2 type-title-3 text-secondary">
        {t('This page doesn’t exist.')} <PrefetchLink to="/home" className="text-key transition-opacity hover:opacity-75">{t('Go to Home')}</PrefetchLink>
      </p>
    </>
  );
}
