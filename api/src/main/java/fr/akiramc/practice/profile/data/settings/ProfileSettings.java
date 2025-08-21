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

    boolean isLobbyVisibility();

    void setLobbyVisibility(boolean visible);

    boolean isPartyInvites();

    void setPartyInvites(boolean partyInvites);

    boolean isPeakEloInTabElo();

    void setPeakEloInTabElo(boolean peakEloInTabElo);

    boolean isTitles();

    void setTitles(boolean titles);

    boolean isBlockHitSounds();

    void setBlockHitSounds(boolean blockHitSound);

    boolean isRankPrefix();

    void setRankPrefix(boolean rankPrefix);

    boolean isFlying();

    void setFlying(boolean flying);
}
