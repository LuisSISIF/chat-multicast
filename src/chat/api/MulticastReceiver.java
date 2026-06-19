package chat.api;

import java.net.DatagramPacket;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.MulticastSocket;
import java.net.NetworkInterface;

public class MulticastReceiver implements Receiver {

    private MulticastSocket socket;

    private MessageContainer container;

    private String groupAddress;

    private int groupPort;

    public MulticastReceiver(
            String groupAddress,
            int groupPort,
            MessageContainer container
    ) throws ChatException {

        this.groupAddress = groupAddress;
        this.groupPort = groupPort;
        this.container = container;

        try {

            InetAddress group =
                    InetAddress.getByName(groupAddress);

            socket =
                    new MulticastSocket(groupPort);

            socket.setReuseAddress(true);

            NetworkInterface network =
                    NetworkInterface.getByInetAddress(
                            InetAddress.getLocalHost()
                    );

            if (network != null) {

                socket.joinGroup(
                        new InetSocketAddress(
                                group,
                                groupPort
                        ),
                        network
                );

            } else {

                socket.joinGroup(group);
            }

            System.out.println(
                    "Entrou no grupo "
                            + groupAddress
                            + ":"
                            + groupPort
            );

            container.newMessage(
                    "[SISTEMA] Conectado ao grupo "
                            + groupAddress
                            + ":"
                            + groupPort
            );

            new Thread(this).start();

        } catch (Exception e) {

            throw new ChatException(
                    "Erro ao iniciar Multicast Receiver.",
                    e
            );
        }
    }

    @Override
    public void run() {

        while (true) {

            try {

                byte[] buffer =
                        new byte[1024];

                DatagramPacket packet =
                        new DatagramPacket(
                                buffer,
                                buffer.length
                        );

                System.out.println("Esperando pacote...");

                socket.receive(packet);

                String message =
                        new String(
                                packet.getData(),
                                0,
                                packet.getLength()
                        );

                System.out.println(
                        "Recebido de "
                                + packet.getAddress()
                                + ": "
                                + message
                );

                container.newMessage(message);

            } catch (Exception e) {

                e.printStackTrace();

                container.newMessage(
                        "Erro ao receber mensagem multicast: "
                                + e.getMessage()
                );
            }
        }
    }
}