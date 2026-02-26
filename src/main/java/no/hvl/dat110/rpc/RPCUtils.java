package no.hvl.dat110.rpc;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

public class RPCUtils {

	public static byte[] encapsulate(byte rpcid, byte[] payload) {

		if (payload == null) {
			payload = new byte[0];
		}

		byte[] rpcmsg = new byte[1 + payload.length];
		rpcmsg[0] = rpcid;
		System.arraycopy(payload, 0, rpcmsg, 1, payload.length);

		return rpcmsg;
	}

	public static byte[] decapsulate(byte[] rpcmsg) {

		if (rpcmsg == null || rpcmsg.length == 0) {
			throw new IllegalArgumentException("rpcmsg is null or empty");
		}

		return Arrays.copyOfRange(rpcmsg, 1, rpcmsg.length);
	}

	// convert String to byte array
	public static byte[] marshallString(String str) {

		if (str == null) {
			return new byte[0];
		}

		return str.getBytes(StandardCharsets.UTF_8);
	}

	// convert byte array to a String
	public static String unmarshallString(byte[] data) {

		if (data == null) {
			return null;
		}

		return new String(data, StandardCharsets.UTF_8);
	}

	public static byte[] marshallVoid() {
		return new byte[0];
	}

	public static void unmarshallVoid(byte[] data) {
		// nothing to do for void
	}

	// convert boolean to a byte array representation
	public static byte[] marshallBoolean(boolean b) {

		byte[] encoded = new byte[1];
		encoded[0] = (byte) (b ? 1 : 0);
		return encoded;
	}

	// convert byte array to a boolean representation
	public static boolean unmarshallBoolean(byte[] data) {

		if (data == null || data.length == 0) {
			throw new IllegalArgumentException("Invalid boolean encoding");
		}

		return (data[0] > 0);
	}

	// integer to byte array representation
	public static byte[] marshallInteger(int x) {

		ByteBuffer buffer = ByteBuffer.allocate(Integer.BYTES);
		buffer.putInt(x);
		return buffer.array();
	}

	// byte array representation to integer
	public static int unmarshallInteger(byte[] data) {

		if (data == null || data.length != Integer.BYTES) {
			throw new IllegalArgumentException("Invalid integer encoding");
		}

		return ByteBuffer.wrap(data).getInt();
	}
}
