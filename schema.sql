-- NEXUS Messenger: начальная схема Supabase.
-- Выполнить целиком в Supabase Dashboard -> SQL Editor -> New query.

create table if not exists public.profiles (
  id uuid primary key references auth.users(id) on delete cascade,
  username text unique,
  display_name text not null default 'Пользователь',
  avatar_url text,
  created_at timestamptz not null default now()
);

create table if not exists public.chats (
  id uuid primary key default gen_random_uuid(),
  title text,
  is_group boolean not null default false,
  created_by uuid not null references auth.users(id) on delete cascade,
  created_at timestamptz not null default now()
);

create table if not exists public.chat_members (
  chat_id uuid not null references public.chats(id) on delete cascade,
  user_id uuid not null references auth.users(id) on delete cascade,
  member_role text not null default 'member' check (member_role in ('owner','admin','member')),
  joined_at timestamptz not null default now(),
  primary key (chat_id, user_id)
);

create table if not exists public.messages (
  id bigint generated always as identity primary key,
  chat_id uuid not null references public.chats(id) on delete cascade,
  sender_id uuid not null references auth.users(id) on delete cascade,
  body text not null check (char_length(body) between 1 and 10000),
  created_at timestamptz not null default now(),
  edited_at timestamptz
);

create index if not exists messages_chat_created_idx on public.messages(chat_id, created_at desc);
create index if not exists chat_members_user_idx on public.chat_members(user_id);

alter table public.profiles enable row level security;
alter table public.chats enable row level security;
alter table public.chat_members enable row level security;
alter table public.messages enable row level security;

-- Профили доступны авторизованным пользователям; менять можно только свой.
create policy "profiles_read_authenticated" on public.profiles
for select to authenticated using (true);
create policy "profiles_insert_self" on public.profiles
for insert to authenticated with check (id = auth.uid());
create policy "profiles_update_self" on public.profiles
for update to authenticated using (id = auth.uid()) with check (id = auth.uid());

-- Участник видит только чаты, в которых состоит.
create policy "chats_read_members" on public.chats
for select to authenticated using (
  exists (select 1 from public.chat_members m where m.chat_id = id and m.user_id = auth.uid())
);
create policy "chats_create_self" on public.chats
for insert to authenticated with check (created_by = auth.uid());

create policy "members_read_same_chat" on public.chat_members
for select to authenticated using (
  exists (select 1 from public.chat_members mine where mine.chat_id = chat_id and mine.user_id = auth.uid())
);
create policy "members_add_self" on public.chat_members
for insert to authenticated with check (user_id = auth.uid());

create policy "messages_read_chat_members" on public.messages
for select to authenticated using (
  exists (select 1 from public.chat_members m where m.chat_id = chat_id and m.user_id = auth.uid())
);
create policy "messages_send_as_self" on public.messages
for insert to authenticated with check (
  sender_id = auth.uid() and
  exists (select 1 from public.chat_members m where m.chat_id = chat_id and m.user_id = auth.uid())
);
create policy "messages_edit_own" on public.messages
for update to authenticated using (sender_id = auth.uid()) with check (sender_id = auth.uid());

-- Автоматически создаём профиль при регистрации через Supabase Auth.
create or replace function public.handle_new_user()
returns trigger
language plpgsql
security definer set search_path = ''
as $$
begin
  insert into public.profiles (id, display_name)
  values (new.id, coalesce(new.raw_user_meta_data ->> 'display_name', 'Пользователь'))
  on conflict (id) do nothing;
  return new;
end;
$$;

drop trigger if exists on_auth_user_created on auth.users;
create trigger on_auth_user_created
after insert on auth.users
for each row execute procedure public.handle_new_user();

-- Включить Realtime для новых сообщений (если ещё не включено).
alter publication supabase_realtime add table public.messages;
