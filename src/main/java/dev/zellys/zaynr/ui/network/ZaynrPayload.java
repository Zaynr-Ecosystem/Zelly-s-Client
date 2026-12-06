/*
 * Copyright (c) 2026 Zar
 *
 * This file is part of Zaynr-Client <https://github.com/Zaynr-Ecosystem/Zaynr-Client>.
 *
 * Zaynr-Client is licensed under the PolyForm Noncommercial License 1.0.0,
 * plus this project's additional terms. Both are included in full in the
 * LICENSE file at the root of this repository.
 *
 * You may view, study, and modify this file for any noncommercial purpose.
 * You may not use it, or any modified version of it, for commercial purposes,
 * in a closed-source product, or for passive monetization. See LICENSE for
 * the complete terms, including the rules on forks and independent projects.
 */
package dev.zellys.zaynr.ui.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record ZaynrPayload(String subprotocol, String messageType, String data) implements CustomPacketPayload {

    public static final Identifier CHANNEL_ID = Identifier.fromNamespaceAndPath("zelly", "clientmod");
    public static final CustomPacketPayload.Type<ZaynrPayload> TYPE = new CustomPacketPayload.Type<>(CHANNEL_ID);

    public static final StreamCodec<FriendlyByteBuf, ZaynrPayload> CODEC = StreamCodec.ofMember(
        ZaynrPayload::write,
        ZaynrPayload::new
    );

    public ZaynrPayload(FriendlyByteBuf buf) {
        this(buf.readUtf(64), buf.readUtf(64), buf.readUtf(262144));
    }

    public void write(FriendlyByteBuf buf) {
        buf.writeUtf(this.subprotocol, 64);
        buf.writeUtf(this.messageType, 64);
        buf.writeUtf(this.data, 262144);
    }

    @Override
    public CustomPacketPayload.Type<ZaynrPayload> type() {
        return TYPE;
    }
}
