package fr.lacaleche.core.redis.example;

import fr.lacaleche.core.redis.packet.PacketReader;
import fr.lacaleche.core.redis.packet.Received;
import fr.lacaleche.core.redis.request.Asked;

public final class WarpListener {

    private final WarpsModule module;

    public WarpListener(WarpsModule module) {
        this.module = module;
    }

    @PacketReader
    void onMove(Received<WarpMoved> received) {
        this.module.tasks().main().run(() -> this.module.put(received.packet().warp(), received.packet().place()));
    }

    @PacketReader
    void onQuestion(Asked<WarpPlace, WhereIsWarp> asked) {
        this.module.tasks().main().run(() -> this.answer(asked));
    }

    private void answer(Asked<WarpPlace, WhereIsWarp> asked) {
        WarpPlace place = this.module.find(asked.packet().warp());
        if (place == null) asked.reject("No warp is named " + asked.packet().warp());
        else asked.accept(place);
    }
}
