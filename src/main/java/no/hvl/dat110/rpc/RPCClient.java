package no.hvl.dat110.rpc;

import no.hvl.dat110.messaging.Message;
import no.hvl.dat110.messaging.MessageConnection;
import no.hvl.dat110.messaging.MessagingClient;

public class RPCClient {

	// underlying messaging client used for RPC communication
	private MessagingClient msgclient;

	// underlying messaging connection used for RPC communication
	private MessageConnection connection;

	public RPCClient(String server, int port) {
		msgclient = new MessagingClient(server, port);
	}

	public void connect() {
		connection = msgclient.connect();
	}

	public void disconnect() {
		if (connection != null) {
			connection.close();
			connection = null;
		}
	}

	/*
	 Make a remote call on the method on the RPC server by sending an RPC request message and receive an RPC reply message

	 rpcid is the identifier on the server side of the method to be called
	 param is the marshalled parameter of the method to be called
	*/
	public byte[] call(byte rpcid, byte[] param) {

		// 1) encapsulate rpcid+param into an RPC request payload (byte[])
		byte[] requestPayload = RPCUtils.encapsulate(rpcid, param);

		// 2) send as a Message via messaging layer
		connection.send(new Message(requestPayload));

		// 3) receive reply as Message
		Message reply = connection.receive();

		// 4) decapsulate RPC reply payload into return value bytes
		return RPCUtils.decapsulate(reply.getData());
	}

}
