-- Both applications and direct edits can change the wiki. Notify only on commit,
-- including the previous owner when a character, role or rule moves.
create function notify_wiki_navigation() returns trigger
    language plpgsql as $$
declare
    previous text;
    current_value text;
begin
    if tg_op = 'TRUNCATE' then
        perform pg_notify('wiki_reset', '');
        return null;
    end if;

    if tg_table_name = 'character' then
        -- A full record save can set these columns while editing only private notes.
        if tg_op = 'UPDATE' and (old.wiki_user_id, old.name, old.short_name, old.slug, old.image)
                is not distinct from (new.wiki_user_id, new.name, new.short_name, new.slug, new.image) then
            return null;
        end if;
        if tg_op <> 'UPDATE' or (old.name, old.slug, old.wiki_user_id) is distinct from (new.name, new.slug, new.wiki_user_id) then
            perform pg_notify('wiki_guild', '');
        end if;
        if exists (select 1 from wiki_user where username = 'Guest' and id in (old.wiki_user_id, new.wiki_user_id)) then
            perform pg_notify('wiki_guest', '');
        end if;
    elsif tg_table_name = 'wiki_user' then
        if old.username = 'Guest' or new.username = 'Guest' then
            perform pg_notify('wiki_guest', '');
        end if;
    end if;

    previous := to_jsonb(old) ->> tg_argv[1];
    current_value := to_jsonb(new) ->> tg_argv[1];

    if previous is not null then
        perform pg_notify(tg_argv[0], previous);
    end if;
    if current_value is not null and current_value is distinct from previous then
        perform pg_notify(tg_argv[0], current_value);
    end if;
    return null;
end;
$$;

create trigger wiki_navigation after insert or update or delete on wiki_user
    for each row execute function notify_wiki_navigation('wiki_account', 'id');
create trigger wiki_navigation after insert or update or delete on wiki_user_role
    for each row execute function notify_wiki_navigation('wiki_account', 'wiki_user_id');
create trigger wiki_navigation after insert or update or delete on vallterra_user
    for each row execute function notify_wiki_navigation('wiki_preferences', 'id');
create trigger wiki_navigation after insert or update or delete on casbin_rule
    for each row execute function notify_wiki_navigation('wiki_subject', 'v0');
create trigger wiki_navigation after insert or update of wiki_user_id, name, short_name, slug, image or delete on character
    for each row execute function notify_wiki_navigation('wiki_account', 'wiki_user_id');

do $$
declare
    relation text;
begin
    foreach relation in array array['wiki_user', 'wiki_user_role', 'vallterra_user', 'casbin_rule', 'character'] loop
        execute format('create trigger wiki_navigation_reset after truncate on %I
            for each statement execute function notify_wiki_navigation()', relation);
    end loop;
end;
$$;
