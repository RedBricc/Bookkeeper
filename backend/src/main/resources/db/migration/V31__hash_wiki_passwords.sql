-- The retired wiki compared every password directly. Refuse silent BCrypt truncation.
do $$
begin
    if not exists (select from wiki_user) then
        return;
    end if;

    if exists (select from wiki_user where octet_length(password) > 72) then
        raise exception 'A wiki password exceeds the BCrypt limit of 72 bytes';
    end if;

    create extension if not exists pgcrypto;

    update wiki_user
    set password = crypt(password, gen_salt('bf', 10));
end;
$$;
