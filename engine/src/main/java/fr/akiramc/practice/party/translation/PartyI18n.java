package fr.akiramc.practice.party.translation;

import fr.akiramc.shared.i18n.Translatable;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class PartyI18n implements Translatable {
    private String partyCreate = "Vous venez de §acréer§f une §dparty§f.";

    @Override
    public String id() {
        return "party";
    }
}
