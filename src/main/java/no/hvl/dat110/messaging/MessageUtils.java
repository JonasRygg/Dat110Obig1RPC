package no.hvl.dat110.messaging;

import java.util.Arrays;

public class MessageUtils {

	public static final int SEGMENTSIZE = 128;

	public static int MESSAGINGPORT = 8080;
	public static String MESSAGINGHOST = "localhost";

	public static byte[] encapsulate(Message message) {

		if (message == null) {
			throw new IllegalArgumentException("Message cannot be null");
		}

		byte[] data = message.getData();
		if (data == null) {
			throw new IllegalArgumentException("Message data cannot be null");
		}
		if (data.length > 127) {
			throw new IllegalArgumentException("Message data cannot exceed 127 bytes");
		}

		byte[] segment = new byte[SEGMENTSIZE];

		// first byte = payload length
		segment[0] = (byte) data.length;

		// copy payload into segment starting at index 1
		System.arraycopy(data, 0, segment, 1, data.length);

		return segment;
	}

	public static Message decapsulate(byte[] segment) {

		if (segment == null) {
			throw new IllegalArgumentException("Segment cannot be null");
		}
		if (segment.length != SEGMENTSIZE) {
			throw new IllegalArgumentException("Segment must be exactly " + SEGMENTSIZE + " bytes");
		}

		int length = segment[0] & 0xFF; // treat as unsigned

		if (length > 127) {
			throw new IllegalArgumentException("Invalid payload length: " + length);
		}

		byte[] data = Arrays.copyOfRange(segment, 1, 1 + length);
		return new Message(data);
	}

}
