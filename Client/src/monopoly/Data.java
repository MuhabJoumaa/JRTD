package monopoly;

import java.io.Serializable;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class Data implements Serializable {

    private static final long serialVersionUID = 1L;
    private final Map<String, Boolean> playersQueue;
    private final Map<String, Double> playersPoints;
    private final Map<String, String> playersNicknames;
    private final boolean stopGame;
    private final String winner;

    public Data(
            Map<String, Boolean> playersQueue,
            Map<String, Double> playersPoints,
            Map<String, String> playersNicknames,
            boolean stopGame,
            String winner) {
        this.playersQueue = Collections.unmodifiableMap(
                new HashMap<>(playersQueue)
        );
        this.playersPoints = Collections.unmodifiableMap(
                new HashMap<>(playersPoints)
        );
        this.playersNicknames = Collections.unmodifiableMap(
                new HashMap<>(playersNicknames)
        );
        this.stopGame = stopGame;
        this.winner = winner;
    }

    public Map<String, Boolean> getPlayersQueue() {
        return this.playersQueue;
    }

    public Map<String, Double> getPlayersPoints() {
        return this.playersPoints;
    }

    public Map<String, String> getPlayersNicknames() {
        return this.playersNicknames;
    }

    public boolean getGameStopFlag() {
        return this.stopGame;
    }

    public String getWinner() {
        return this.winner;
    }
}
