package no.hvl.dat110.rpc;

import java.util.Arrays;
import java.util.HashMap;

import no.hvl.dat110.messaging.Message;
import no.hvl.dat110.messaging.MessageConnection;
import no.hvl.dat110.messaging.MessagingServer;

public class RPCServer {

	private MessagingServer msgserver;
	private MessageConnection connection;

	// hashmap to register RPC methods which are required to extend RPCRemoteImpl
	// the key in the hashmap is the RPC identifier of the method
	private HashMap<Byte, RPCRemoteImpl> services;

	public RPCServer(int port) {

		this.msgserver = new MessagingServer(port);
		this.services = new HashMap<Byte, RPCRemoteImpl>();

	}

	public void run() {

		// the stop RPC method is built into the server
		RPCRemoteImpl rpcstop = new RPCServerStopImpl(RPCCommon.RPIDSTOP, this);

		System.out.println("RPC SERVER RUN - Services: " + services.size());

		connection = msgserver.accept();

		System.out.println("RPC SERVER ACCEPTED");

		boolean stop = false;

		while (!stop) {

			byte rpcid = 0;
			Message requestmsg, replymsg;

			// receive a Message containing an RPC request
			requestmsg = connection.receive();
			if (requestmsg == null) {
				continue;
			}

			byte[] requestdata = requestmsg.getData();
			if (requestdata == null || requestdata.length == 0) {
				continue;
			}

			// extract the identifier for the RPC method to be invoked (first byte)
			rpcid = requestdata[0];

			// extract the method's parameter (remaining bytes, may be empty)
			byte[] param = Arrays.copyOfRange(requestdata, 1, requestdata.length);

			// lookup the method to be invoked
			RPCRemoteImpl service = services.get(rpcid);
			if (service == null) {
				// no service registered for this id; ignore (or could throw)
				continue;
			}

			// invoke the method and pass the param
			byte[] returnval = service.invoke(param);

			// encapsulate return value in reply: first byte rpcid, then return bytes (if any)
			byte[] replydata;
			if (returnval == null) {
				replydata = new byte[] { rpcid };
			} else {
				replydata = new byte[1 + returnval.length];
				replydata[0] = rpcid;
				System.arraycopy(returnval, 0, replydata, 1, returnval.length);
			}

			// send back the message containing the RPC reply
			replymsg = new Message(replydata);
			connection.send(replymsg);

			// stop the server if it was stop method that was called
			if (rpcid == RPCCommon.RPIDSTOP) {
				stop = true;
			}
		}

	}

	// used by server side method implementations to register themselves in the RPC server
	public void register(byte rpcid, RPCRemoteImpl impl) {
		services.put(rpcid, impl);
	}

	public void stop() {

		if (connection != null) {
			connection.close();
		} else {
			System.out.println("RPCServer.stop - connection was null");
		}

		if (msgserver != null) {
			msgserver.stop();
		} else {
			System.out.println("RPCServer.stop - msgserver was null");
		}

	}
}
