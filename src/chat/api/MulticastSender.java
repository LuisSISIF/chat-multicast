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

        try {

            MulticastSocket socket =
                    new MulticastSocket();

            InetAddress group =
                    InetAddress.getByName(
                            groupAddress
                    );

            byte[] data =
                    message.getBytes();

            DatagramPacket packet =
                    new DatagramPacket(
                            data,
                            data.length,
                            group,
                            groupPort
                    );

            socket.send(packet);

            socket.close();

        } catch (Exception e) {

            throw new ChatException(
                    "Erro ao enviar mensagem multicast.",
                    e
            );
        }
    }
}