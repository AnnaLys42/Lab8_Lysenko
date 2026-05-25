package server;

import common.Participant;
import common.RemoteService;

import org.w3c.dom.*;
import javax.xml.parsers.*;
import javax.xml.transform.*;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.File;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;
import java.util.*;
import java.lang.reflect.Field;

public class ConferenceServer implements RemoteService {
    private final Set<Participant> participants = new LinkedHashSet<>();

    @Override
    public void registerParticipant(Participant participant) throws RemoteException {
        if (participant == null || participant.getName() == null || participant.getEmail() == null) {
            throw new RemoteException("Invalid participant data");
        }
        participants.add(participant);
        System.out.println("[SERVER] Registered: " + participant);
    }

    @Override
    public List<Participant> getAllParticipants() throws RemoteException {
        return new ArrayList<>(participants);
    }

    @Override
    public void exportToXML(String filePath) throws RemoteException {
        try {
            DocumentBuilderFactory docFactory = DocumentBuilderFactory.newInstance();
            DocumentBuilder docBuilder = docFactory.newDocumentBuilder();
            Document doc = docBuilder.newDocument();

            Element rootElement = doc.createElement("conference");
            doc.appendChild(rootElement);

            Element participantsElement = doc.createElement("participants");
            rootElement.appendChild(participantsElement);

            for (Participant p : participants) {
                Element participantElement = createParticipantElementViaReflection(doc, p);
                participantsElement.appendChild(participantElement);
            }

            TransformerFactory transformerFactory = TransformerFactory.newInstance();
            Transformer transformer = transformerFactory.newTransformer();
            transformer.setOutputProperty(OutputKeys.INDENT, "yes");
            transformer.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "2");
            DOMSource source = new DOMSource(doc);
            StreamResult result = new StreamResult(new File(filePath));
            transformer.transform(source, result);

            System.out.println("[SERVER] Exported to " + filePath);
        } catch (Exception e) {
            throw new RemoteException("XML export failed: " + e.getMessage(), e);
        }
    }

    // Перетворення через рефлексію
    private Element createParticipantElementViaReflection(Document doc, Participant p) throws Exception {
        Element participantElement = doc.createElement("participant");

        Field[] fields = Participant.class.getDeclaredFields();
        for (Field field : fields) {
            field.setAccessible(true);
            Object value = field.get(p);
            if (value != null) {
                Element fieldElement = doc.createElement(field.getName());
                fieldElement.appendChild(doc.createTextNode(value.toString()));
                participantElement.appendChild(fieldElement);
            }
        }
        return participantElement;
    }

    @Override
    public void importFromXML(String filePath) throws RemoteException {
        try {
            DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
            DocumentBuilder dBuilder = dbFactory.newDocumentBuilder();
            Document doc = dBuilder.parse(new File(filePath));
            doc.getDocumentElement().normalize();

            NodeList participantNodes = doc.getElementsByTagName("participant");
            int count = 0;

            for (int i = 0; i < participantNodes.getLength(); i++) {
                Node node = participantNodes.item(i);
                if (node.getNodeType() == Node.ELEMENT_NODE) {
                    Participant p = parseParticipantFromNodeViaReflection((Element) node);
                    if (p != null && p.getEmail() != null) {
                        participants.add(p);
                        count++;
                    }
                }
            }
            System.out.println("[SERVER] Imported " + count + " participants from " + filePath);
        } catch (Exception e) {
            throw new RemoteException("XML import failed: " + e.getMessage(), e);
        }
    }

    // Універсальне парсення через рефлексію
    private Participant parseParticipantFromNodeViaReflection(Element element) throws Exception {
        Participant p = new Participant();

        Field[] fields = Participant.class.getDeclaredFields();
        for (Field field : fields) {
            NodeList nodes = element.getElementsByTagName(field.getName());
            if (nodes.getLength() > 0) {
                String value = nodes.item(0).getTextContent();
                field.setAccessible(true);
                field.set(p, value);
            }
        }
        return p;
    }

    // Запуск RMI сервера
    public static void main(String[] args) {
        try {
            ConferenceServer server = new ConferenceServer();
            RemoteService stub = (RemoteService) UnicastRemoteObject.exportObject(server, 0);

            Registry registry = LocateRegistry.createRegistry(1099);
            registry.rebind("ConferenceService", stub);

            System.out.println("[SERVER] RMI Server is running on port 1099...");
            System.out.println("[SERVER] Service bound as 'ConferenceService'");

            // Додаємо приклад завантаження з XML при старті
            try {
                server.importFromXML("participants.xml");
            } catch (Exception e) {
                System.out.println("[SERVER] No existing data file found.");
            }

        } catch (Exception e) {
            System.err.println("[SERVER] Server exception: " + e.getMessage());
            e.printStackTrace();
        }
    }
}