-- Migration 001: Add accounts, capture_events, sync indexes

-- New accounts table
CREATE TABLE IF NOT EXISTS public.accounts (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  book_id UUID NOT NULL REFERENCES public.books(id) ON DELETE CASCADE,
  name TEXT NOT NULL,
  type TEXT NOT NULL CHECK (type IN ('cash','bank','ewallet','credit','investment','other')),
  currency TEXT NOT NULL DEFAULT 'INR',
  opening_balance NUMERIC(12,2) NOT NULL DEFAULT 0,
  archived BOOLEAN NOT NULL DEFAULT FALSE,
  created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  deleted_at TIMESTAMPTZ,
  UNIQUE (book_id, name)
);
CREATE INDEX IF NOT EXISTS ON public.accounts (book_id) WHERE NOT archived;

-- Expenses: add type, account_id, deleted_at
ALTER TABLE public.expenses ADD COLUMN IF NOT EXISTS type TEXT NOT NULL DEFAULT 'expense' CHECK (type IN ('expense','income'));
ALTER TABLE public.expenses ADD COLUMN IF NOT EXISTS account_id UUID REFERENCES public.accounts(id);
ALTER TABLE public.expenses ADD COLUMN IF NOT EXISTS deleted_at TIMESTAMPTZ;
CREATE INDEX IF NOT EXISTS ON public.expenses (book_id, updated_at DESC);

-- Capture events: parsed but unconfirmed transactions
CREATE TABLE IF NOT EXISTS public.capture_events (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  book_id UUID NOT NULL REFERENCES public.books(id) ON DELETE CASCADE,
  raw_text TEXT NOT NULL,
  source TEXT NOT NULL,  -- 'sms' | 'notification' | 'share' | 'ocr' | 'manual'
  sender TEXT,
  parsed JSONB NOT NULL DEFAULT '{}',  -- {amount, merchant, date, category_hint, confidence}
  confidence REAL NOT NULL DEFAULT 0,
  status TEXT NOT NULL DEFAULT 'pending' CHECK (status IN ('pending','confirmed','rejected','duplicate')),
  dedup_hash TEXT NOT NULL,
  created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  reviewed_at TIMESTAMPTZ
);
CREATE UNIQUE INDEX IF NOT EXISTS ON public.capture_events (dedup_hash);
CREATE INDEX IF NOT EXISTS ON public.capture_events (book_id, status, created_at DESC);

-- Add updated_at + deleted_at to tables missing them
ALTER TABLE public.categories ADD COLUMN IF NOT EXISTS updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW();
ALTER TABLE public.categories ADD COLUMN IF NOT EXISTS deleted_at TIMESTAMPTZ;
ALTER TABLE public.sources ADD COLUMN IF NOT EXISTS updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW();
ALTER TABLE public.sources ADD COLUMN IF NOT EXISTS deleted_at TIMESTAMPTZ;
ALTER TABLE public.payment_modes ADD COLUMN IF NOT EXISTS updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW();
ALTER TABLE public.payment_modes ADD COLUMN IF NOT EXISTS deleted_at TIMESTAMPTZ;
ALTER TABLE public.budgets ADD COLUMN IF NOT EXISTS updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW();
ALTER TABLE public.budgets ADD COLUMN IF NOT EXISTS deleted_at TIMESTAMPTZ;
ALTER TABLE public.autopay ADD COLUMN IF NOT EXISTS deleted_at TIMESTAMPTZ;

-- Touch triggers
CREATE OR REPLACE FUNCTION public.touch_updated_at() RETURNS TRIGGER AS $$
BEGIN
  NEW.updated_at := NOW();
  RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER accounts_touch BEFORE UPDATE ON public.accounts FOR EACH ROW EXECUTE FUNCTION public.touch_updated_at();
CREATE TRIGGER capture_touch BEFORE UPDATE ON public.capture_events FOR EACH ROW EXECUTE FUNCTION public.touch_updated_at();

-- RLS
ALTER TABLE public.accounts ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.capture_events ENABLE ROW LEVEL SECURITY;
CREATE POLICY accounts_owner ON public.accounts FOR ALL USING (public.owns_book(book_id)) WITH CHECK (public.owns_book(book_id));
CREATE POLICY capture_owner ON public.capture_events FOR ALL USING (public.owns_book(book_id)) WITH CHECK (public.owns_book(book_id));

-- Sync indexes
CREATE INDEX IF NOT EXISTS ON public.expenses (book_id, updated_at);
CREATE INDEX IF NOT EXISTS ON public.accounts (book_id, updated_at);
CREATE INDEX IF NOT EXISTS ON public.categories (book_id, updated_at);
CREATE INDEX IF NOT EXISTS ON public.sources (book_id, updated_at);
CREATE INDEX IF NOT EXISTS ON public.payment_modes (book_id, updated_at);
CREATE INDEX IF NOT EXISTS ON public.budgets (book_id, updated_at);
CREATE INDEX IF NOT EXISTS ON public.autopay (book_id, updated_at);
CREATE INDEX IF NOT EXISTS ON public.capture_events (book_id, updated_at);
