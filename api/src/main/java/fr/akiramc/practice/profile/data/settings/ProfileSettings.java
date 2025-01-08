package fr.akiramc.practice.profile.data.settings;

public interface ProfileSettings {
    boolean isDuelRequests();

    void setDuelRequests(boolean duelRequests);

    boolean isOnlyRanked();

    void setOnlyRanked(boolean onlyRanked);

    int getPingRange();

    void setPingRange(int pingRange);

    boolean isEloTab();

    void setEloTab(boolean eloTab);
}
