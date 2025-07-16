package com.bahadir;

import com.jcraft.jsch.*;

import java.io.IOException;

public class SSHHelper {

    private static final String REMOTE_HOST = "localhost";
    private static final String USERNAME = "bahadir";
    private static final String PASSWORD = "*********";
    private static final int PORT = 2222;

    public static void executeSSHCommand(String command) throws JSchException {
        JSch jsch = new JSch();
        Session session = jsch.getSession(USERNAME, REMOTE_HOST, PORT);
        session.setPassword(PASSWORD);
        session.setConfig("StrictHostKeyChecking", "no");
        session.connect();

        ChannelExec channel = (ChannelExec) session.openChannel("exec");
        channel.setCommand(command);
        channel.connect();

        // Output the command's response
        java.io.InputStream in = null;
        try {
            in = channel.getInputStream();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        int readByte;
        while (true) {
            try {
                if (!((readByte = in.read()) != 0xffffffff)) break;
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            System.out.print((char) readByte);
        }
        channel.disconnect();
        session.disconnect();
    }

    // Method to perform SCP file transfer
    public static void scpFile(String localFilePath, String remoteFilePath) throws JSchException, SftpException {
        JSch jsch = new JSch();
        Session session = jsch.getSession(USERNAME, REMOTE_HOST, PORT);
        session.setPassword(PASSWORD);
        session.setConfig("StrictHostKeyChecking", "no");
        session.connect();

        ChannelSftp sftp = (ChannelSftp) session.openChannel("sftp");
        sftp.connect();
        sftp.put(localFilePath, remoteFilePath);  // Upload the local file to remote
        sftp.exit();
        session.disconnect();
    }
}

