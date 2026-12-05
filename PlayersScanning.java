package monopoly;

import java.util.TimerTask;

/**
 *
 * @author muhab
 */
public interface PlayersScanning {

    public TimerTask scanningPlayersTask(String part);

    public TimerTask scanningPlayersTask();

    public void scanForPlayers(String part);

    public void scanForPlayers();

}
