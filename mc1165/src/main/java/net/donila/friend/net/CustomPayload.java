package net.donila.friend.net;

import net.minecraft.network.PacketByteBuf;
import net.minecraft.util.Identifier;

/**
 * Слой совместимости: в 1.16.5 нет CustomPayload (появился в 1.20.5).
 * Здесь повторяем ровно ту форму API, которую использует код мода,
 * чтобы в 22 классах пакетов менялся только импорт.
 */
public interface CustomPayload {
    Id<? extends CustomPayload> getId();

    /** Идентификатор канала (в 1.16.5 — просто Identifier). */
    final class Id<T extends CustomPayload> {
        private final Identifier id;

        public Id(Identifier id) {
            this.id = id;
        }

        public Identifier id() {
            return this.id;
        }

        @Override
        public String toString() {
            return this.id.toString();
        }
    }

    @FunctionalInterface
    interface Writer<V> {
        void write(V value, PacketByteBuf buf);
    }

    @FunctionalInterface
    interface Reader<B extends PacketByteBuf, V> {
        V read(B buf);
    }

    static <B extends PacketByteBuf, V extends CustomPayload> PacketCodec<B, V> codecOf(Writer<V> writer, Reader<B, V> reader) {
        return new PacketCodec<B, V>() {
            @Override
            public void encode(B buf, V value) {
                writer.write(value, buf);
            }

            @Override
            public V decode(B buf) {
                return reader.read(buf);
            }
        };
    }
}
