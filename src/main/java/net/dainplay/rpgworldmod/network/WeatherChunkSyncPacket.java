package net.dainplay.rpgworldmod.network;

import net.dainplay.rpgworldmod.network.ClientWeatherChunkData;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class WeatherChunkSyncPacket {
    private final Operation operation;
    private final List<Entry> entries;

    public WeatherChunkSyncPacket(Operation op, List<Entry> entries) {
        this.operation = op;
        this.entries = entries;
    }

    public WeatherChunkSyncPacket(FriendlyByteBuf buf) {
        this.operation = buf.readEnum(Operation.class);
        int size = buf.readVarInt();
        this.entries = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            int cx = buf.readInt();
            int cz = buf.readInt();
            int weather = buf.readVarInt();
            boolean forceRain = buf.readBoolean();
            boolean activeWeather3 = buf.readBoolean();
            entries.add(new Entry(cx, cz, weather, forceRain, activeWeather3));
        }
    }

    public void toBytes(FriendlyByteBuf buf) {
        buf.writeEnum(operation);
        buf.writeVarInt(entries.size());
        for (Entry e : entries) {
            buf.writeInt(e.chunkX);
            buf.writeInt(e.chunkZ);
            buf.writeVarInt(e.weather);
            buf.writeBoolean(e.forceRain);
            buf.writeBoolean(e.activeWeather3);
        }
    }

    public void handle(Supplier<NetworkEvent.Context> ctxSup) {
        NetworkEvent.Context ctx = ctxSup.get();
        ctx.enqueueWork(() -> ClientWeatherChunkData.handlePacket(operation, entries));
        ctx.setPacketHandled(true);
    }

    public enum Operation { FULL_SYNC, ADD, REMOVE }

    public static class Entry {
        public final int chunkX;
        public final int chunkZ;
        public final int weather;
        public final boolean forceRain;
        
        public final boolean activeWeather3;
        public Entry(int chunkX, int chunkZ, int weather, boolean forceRain, boolean activeWeather3) {
            this.chunkX = chunkX;
            this.chunkZ = chunkZ;
            this.weather = weather;
            this.forceRain = forceRain;
            this.activeWeather3 = activeWeather3;
        }
    }
}