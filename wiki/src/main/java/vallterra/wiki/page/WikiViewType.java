package vallterra.wiki.page;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum WikiViewType {

    NOTES("wiki-page.ftlh"),
    LOGIN("login.ftlh"),
    SELECT_CHARACTER("login.ftlh"),
    SETTINGS("settings.ftlh"),
    PROFILE("profile.ftlh"),
    PROFILE_EDIT("profile.ftlh"),
    PROFILE_UPDATE("profile.ftlh"),
    USER_NOTES("user-notes.ftlh"),
    ADVENTURE("adventure.ftlh"),
    ADVENTURE_EDIT("adventure.ftlh"),
    REWARDS("rewards.ftlh");

    private final String template;

}
