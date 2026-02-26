package no.hvl.dat110.messaging;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class MessagingServer {

	// server-side socket for accepting incoming TCP connections
	private ServerSocket welcomeSocket;

	public MessagingServer(int port) {

		try {
			this.welcomeSocket = new ServerSocket(port);
		} catch (IOException ex) {
			System.out.println("Messaging server: " + ex.getMessage());
			ex.printStackTrace();
		}
	}

	// accept an incoming connection from a client
	public MessageConnection accept() {

		try {
			// accept TCP connection
			Socket clientSocket = welcomeSocket.accept();

			// create messaging connection and return it
			return new MessageConnection(clientSocket);

		} catch (IOException ex) {
			System.out.println("Messaging server accept: " + ex.getMessage());
			ex.printStackTrace();
			return null;
		}
	}

	public void stop() {

		if (welcomeSocket != null) {
			try {
				welcomeSocket.close();
			} catch (IOException ex) {
				System.out.println("Messaging server: " + ex.getMessage());
				ex.printStackTrace();
			}
		}
	}
}
