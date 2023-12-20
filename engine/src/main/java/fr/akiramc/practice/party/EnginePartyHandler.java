package fr.akiramc.practice.party;

import fr.akiramc.practice.PracticeEngine;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

public class EnginePartyHandler implements PartyHandler {
    public final List<Party> parties = new ArrayList<>();
    private final PracticeEngine practiceEngine;

    public EnginePartyHandler(PracticeEngine practiceEngine) {
        this.practiceEngine = practiceEngine;
    }

    @Override
    public Collection<Party> getParties() {
        return Collections.unmodifiableCollection(parties);
    }

    @Override
    public void addParty(Party party) {
        this.parties.add(party);
    }

    @Override
    public void removeParty(Party party) {
        this.parties.remove(party);
    }
}
