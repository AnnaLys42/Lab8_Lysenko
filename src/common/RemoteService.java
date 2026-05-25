package common;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

public interface RemoteService extends Remote {
    void registerParticipant(Participant participant) throws RemoteException;
    List<Participant> getAllParticipants() throws RemoteException;
    void exportToXML(String filePath) throws RemoteException;
    void importFromXML(String filePath) throws RemoteException;
}