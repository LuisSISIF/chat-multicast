package chat.api;

import java.net.DatagramPacket;
import java.net.InetAddress;
import java.net.MulticastSocket;

public class MulticastSender implements Sender {

    private String groupAddress;

    private int groupPort;

    public MulticastSender(
            String groupAddress,
            int groupPort
    ) {

        this.groupAddress = groupAddress;
        this.groupPort = groupPort;
    }

    @Override
    public void send(String message)
            throws ChatException {

        MulticastSocket socket = null;

        try {

            socket = new MulticastSocket();

            // TTL suficiente para a rede local
            socket.setTimeToLive(10);

            // Permite receber o próprio pacote (loopback)
            socket.setLoopbackMode(false);

            InetAddress group =
                    InetAddress.getByName(
                            groupAddress
                    );

            byte[] data =
                    message.getBytes("UTF-8");

            DatagramPacket packet =
                    new DatagramPacket(
                            data,
                            data.length,
                            group,
                            groupPort
                    );

            socket.send(packet);

            System.out.println(
                    "Mensagem enviada para "
                            + groupAddress
                            + ":"
                            + groupPort
                            + " -> "
                            + message
            );

        } catch (Exception e) {

            throw new ChatException(
                    "Erro ao enviar mensagem multicast.",
                    e
            );

        } finally {

            if (socket != null && !socket.isClosed()) {
                socket.close();
            }
        }
    }
}