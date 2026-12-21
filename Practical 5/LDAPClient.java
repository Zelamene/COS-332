
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;
import java.net.UnknownHostException;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class LDAPClient {

    public static void main(String[] args) throws UnknownHostException, IOException {
        Integer port = 389;
        Socket socket = new Socket("localhost", port);
        System.out.println("Connected to LDAP server on port " + port); 

        InputStream in = socket.getInputStream();
        OutputStream out = socket.getOutputStream();

        System.out.println("Enter asset name to search for:");
        Scanner scanner = new Scanner(System.in);
        String assetName = scanner.nextLine();

        // 1. Bind request
        byte[] bindRequest = createBindRequest("cn=admin,dc=assets,dc=com", "student5");
        out.write(bindRequest);
        out.flush();

        byte[] buffer = new byte[4096];
        int bytesRead = in.read(buffer);
        System.out.println("Bytes read: " + bytesRead); 

        if (!parseBindResponse(buffer, bytesRead)) {
            System.out.println("Bind failed! Check credentials.");
            socket.close();
            scanner.close();
            return;
        }
        System.out.println("Bind successful (resultCode = 0, success)");

        // 2. Search request
        byte[] searchRequest = createSearchRequest("ou=Automobiles,dc=assets,dc=com", "cn", assetName);
        out.write(searchRequest);
        out.flush();

        boolean found = false;
        while ((bytesRead = in.read(buffer)) > 0) {
            byte tag = getApplicationTag(buffer, bytesRead);
            if (tag == 100) { // SearchResultEntry (0x64)
                int maxSpeed = parseMaxSpeedFromResponse(buffer, bytesRead);
                if (maxSpeed != -1) {
                    System.out.println("Asset: " + assetName + ", maxSpeed: " + maxSpeed); 
                    found = true;
                }
            } else if (tag == 101) { // SearchResultDone (0x65)
                if (!found) {
                    System.out.println("Asset not found: " + assetName); 
                }
                break;
            }
        }

        // 3. Unbind request
        out.write(createUnbindRequest());
        out.flush();

        socket.close();
        scanner.close();
    }

    private static byte[] createBindRequest(String dn, String password) throws IOException {
        ByteArrayOutputStream message = new ByteArrayOutputStream();
        message.write(2); // INTEGER tag (messageID)
        message.write(1); // length 1
        message.write(1); // messageID = 1

        ByteArrayOutputStream bindBody = new ByteArrayOutputStream();
        bindBody.write(2); // INTEGER tag (version)
        bindBody.write(1); // length 1
        bindBody.write(3); // LDAPv3

        bindBody.write(4); // OCTET STRING tag (name/DN)
        byte[] dnBytes = dn.getBytes("UTF-8");
        bindBody.write(dnBytes.length);
        bindBody.write(dnBytes);

        bindBody.write(128); // Context-specific [0] primitive (simple auth)
        byte[] passBytes = password.getBytes();
        bindBody.write(passBytes.length);
        bindBody.write(passBytes);

        byte[] bindBodyBytes = bindBody.toByteArray();
        message.write(96); // BindRequest tag (0x60)
        message.write(bindBodyBytes.length);
        message.write(bindBodyBytes);

        byte[] messageBytes = message.toByteArray();
        ByteArrayOutputStream packet = new ByteArrayOutputStream();
        packet.write(48); // SEQUENCE tag (0x30)
        packet.write(messageBytes.length);
        packet.write(messageBytes);

        return packet.toByteArray();
    }

    private static boolean parseBindResponse(byte[] response, int length) {
        for (int i = 0; i < length - 4; i++) {
            if ((response[i] & 0xFF) == 97) { // BindResponse tag (0x61)
                int resultCode = response[i + 4] & 0xFF;
                System.out.println("Result code: " + resultCode); 
                return resultCode == 0;
            }
        }
        return false;
    }

    private static void writeLength(ByteArrayOutputStream out, int length) throws IOException {
        if (length < 128) {
            out.write(length);
        } else if (length < 256) {
            out.write(129); // 0x81
            out.write(length);
        } else {
            out.write(130); // 0x82
            out.write((length >> 8) & 0xFF);
            out.write(length & 0xFF);
        }
    }

    private static byte[] createUnbindRequest() throws IOException {
        ByteArrayOutputStream message = new ByteArrayOutputStream();
        message.write(2);  // INTEGER tag (messageID)
        message.write(1);  // length 1
        message.write(3);  // messageID = 3
        message.write(66); // UnbindRequest tag (0x42)
        message.write(0);  // length 0

        byte[] messageBytes = message.toByteArray();
        ByteArrayOutputStream packet = new ByteArrayOutputStream();
        packet.write(48); // SEQUENCE tag (0x30)
        writeLength(packet, messageBytes.length);
        packet.write(messageBytes);

        return packet.toByteArray();
    }

    private static byte getApplicationTag(byte[] data, int length) {
        for (int i = 0; i < length - 1; i++) {
            int b = data[i] & 0xFF;
            if (b >= 96 && b <= 127) { // Application tag range (0x60 - 0x7F)
                return (byte) b;
            }
        }
        return 0;
    }

    private static byte[] createSearchRequest(String baseDN, String attr, String value) throws IOException {
        ByteArrayOutputStream body = new ByteArrayOutputStream();

        byte[] baseDNBytes = baseDN.getBytes(StandardCharsets.UTF_8);
        body.write(4); // OCTET STRING (baseObject)
        body.write(baseDNBytes.length);
        body.write(baseDNBytes);

        body.write(10); // ENUMERATED (scope)
        body.write(1);
        body.write(2);  // wholeSubtree

        body.write(10); // ENUMERATED (derefAliases)
        body.write(1);
        body.write(0);  // neverDerefAliases

        body.write(2);  // INTEGER (sizeLimit)
        body.write(1);
        body.write(0);

        body.write(2);  // INTEGER (timeLimit)
        body.write(1);
        body.write(0);

        body.write(1);  // BOOLEAN (typesOnly)
        body.write(1);
        body.write(0);  // false

        // Equality match filter
        ByteArrayOutputStream filterInner = new ByteArrayOutputStream();
        byte[] attrBytes = attr.getBytes(StandardCharsets.UTF_8);
        byte[] valueBytes = value.getBytes(StandardCharsets.UTF_8);
        filterInner.write(4);
        filterInner.write(attrBytes.length);
        filterInner.write(attrBytes);
        filterInner.write(4);
        filterInner.write(valueBytes.length);
        filterInner.write(valueBytes);
        byte[] filterInnerBytes = filterInner.toByteArray();

        ByteArrayOutputStream filter = new ByteArrayOutputStream();
        filter.write(163); // equalityMatch tag (0xA3)
        filter.write(filterInnerBytes.length);
        filter.write(filterInnerBytes);
        body.write(filter.toByteArray());

        // Requested attributes: ["maxSpeed"]
        ByteArrayOutputStream attributes = new ByteArrayOutputStream();
        byte[] maxSpeedBytes = "maxSpeed".getBytes(StandardCharsets.UTF_8);
        ByteArrayOutputStream maxSpeedEntry = new ByteArrayOutputStream();
        maxSpeedEntry.write(4);
        maxSpeedEntry.write(maxSpeedBytes.length);
        maxSpeedEntry.write(maxSpeedBytes);
        byte[] maxSpeedEntryBytes = maxSpeedEntry.toByteArray();

        attributes.write(48); // SEQUENCE
        attributes.write(maxSpeedEntryBytes.length);
        attributes.write(maxSpeedEntryBytes);
        body.write(attributes.toByteArray());

        byte[] bodyBytes = body.toByteArray();
        ByteArrayOutputStream searchReq = new ByteArrayOutputStream();
        searchReq.write(99); // SearchRequest tag (0x63)
        searchReq.write(bodyBytes.length);
        searchReq.write(bodyBytes);

        ByteArrayOutputStream message = new ByteArrayOutputStream();
        message.write(2); // INTEGER (messageID)
        message.write(1);
        message.write(2); // messageID = 2
        message.write(searchReq.toByteArray());

        byte[] messageBytes = message.toByteArray();
        ByteArrayOutputStream packet = new ByteArrayOutputStream();
        packet.write(48); // SEQUENCE (0x30)
        packet.write(messageBytes.length);
        packet.write(messageBytes);

        return packet.toByteArray();
    }

    private static int parseMaxSpeedFromResponse(byte[] data, int length) {
        int i = 0;
        while (i < length) {
            int tag = data[i++] & 0xFF;
            int len = data[i++] & 0xFF;
            if ((len & 128) != 0) {
                int numLenBytes = len & 127;
                len = 0;
                for (int j = 0; j < numLenBytes; j++) {
                    len = (len << 8) | (data[i++] & 0xFF);
                }
            }

            if (tag == 48) { // SEQUENCE
                continue;
            } else if (tag == 2) { // INTEGER (messageID)
                i += len;
            } else if (tag == 100) { // SearchResultEntry (0x64)
                i++; // skip objectName tag
                int dnLen = data[i++] & 0xFF;
                i += dnLen;

                i++; // skip attributes SEQUENCE tag
                int attrsLen = data[i++] & 0xFF;
                int attrsEnd = i + attrsLen;

                while (i < attrsEnd) {
                    i++; // skip attribute SEQUENCE tag
                    int attrSeqLen = data[i++] & 0xFF;
                    int nextAttr = i + attrSeqLen;

                    i++; // skip attr name tag
                    int attrNameLen = data[i++] & 0xFF;
                    String attrName = new String(data, i, attrNameLen, StandardCharsets.UTF_8);
                    i += attrNameLen;

                    i++; // skip values SET tag
                    i++; // skip value tag
                    // note: bytecode skips 1 byte for SET len too before value tag
                    int valLen = data[i++] & 0xFF;
                    String val = new String(data, i, valLen, StandardCharsets.UTF_8);
                    i += valLen;

                    if (attrName.equals("maxSpeed")) {
                        try {
                            return Integer.parseInt(val.trim());
                        } catch (NumberFormatException e) {
                            return -1;
                        }
                    }
                    i = nextAttr;
                }
            } else {
                i += len;
            }
        }
        return -1;
    }
}
