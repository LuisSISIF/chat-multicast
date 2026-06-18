package chat.api;

import java.net.InetAddress;
import java.net.UnknownHostException;

public class ChatFactory {

    private static final int DEFAULT_RECEIVER_BUFFER_SIZE =
            1000;

    public static Sender build(
            String protocol,
            String serverName,
            int serverPort,
            int localPort,
            MessageContainer container
    ) throws ChatException {

        try {

            // TCP
            if (protocol.equalsIgnoreCase("TCP")) {

                new TCPReceiver(
                        localPort,
                        container
                );

                return new TCPSender(
                        InetAddress.getByName(
                                serverName
                        ),
                        serverPort
                );
            }

            // UDP
            else if (protocol.equalsIgnoreCase("UDP")) {

                new UDPReceiver(
                        localPort,
                        DEFAULT_RECEIVER_BUFFER_SIZE,
                        container
                );

                return new UDPSender(
                        InetAddress.getByName(
                                serverName
                        ),
                        serverPort
                );
            }

            // MULTICAST
            else if (
                    protocol.equalsIgnoreCase(
                            "MULTICAST"
                    )
            ) {

                new MulticastReceiver(
                        serverName,
                        serverPort,
                        container
                );

                return new MulticastSender(
                        serverName,
                        serverPort
                );
            }

            throw new ChatException(
                    "Protocolo inválido.",
                    null
            );

        } catch (UnknownHostException e) {

            throw new ChatException(
                    "Host desconhecido.",
                    e
            );
        }
    }
}