package io.hamlook.aetheria.features.misc.party;

import io.hamlook.aetheria.api.event.HandleEvent;
import io.hamlook.aetheria.events.ASMChatEvent;
import io.hamlook.aetheria.features.party.PartyBootstrap;
import io.hamlook.aetheria.init.RegisterEvents;
import io.hamlook.aetheria.utils.chat.ChatUtils;
import io.hamlook.aetheria.utils.party.PartyUtils;

@RegisterEvents
public class PartyListener {

    @HandleEvent(priority = HandleEvent.HIGHEST, receiveCancelled = true)
    public void onChat(ASMChatEvent event) {
        if (!ChatUtils.isFromServer(event)) return;
        if (event.parsed() != null) return;

        String plain = event.plain();
        if (plain == null) return;
        ChatUtils.PartyMessage whole = ChatUtils.findPartyMessage(plain);
        if (whole != null) {
            PartyUtils.apply(whole);
        } else {
            for (String line : plain.split("\\r?\\n")) {
                PartyUtils.apply(ChatUtils.findPartyMessage(line));
            }
        }

        boolean hide = false;
        for (String line : plain.split("\\r?\\n")) hide |= PartyBootstrap.shouldHide(line);
        if (hide) event.cancel();
    }
}
