package nz.ac.wgtn.swen225.lc.domain;

import java.util.List;

public class MockVisitor implements Visitor {
    List<String> log;

    MockVisitor(List<String> log) {
        log.clear();
        this.log = log;
    }

    @Override
    public void onGameStart() {
        log.add("Game Started");
    }

    @Override
    public void onPlayerDeath() {
        log.add("Player Death");
    }

    @Override
    public void onLevelComplete() {
        log.add("Level Complete");
    }

    @Override
    public void onPlayerStep() {
        log.add("Player Step");
    }

    @Override
    public void onPlayerFreeze() {
        log.add("Player Freeze");
    }

    @Override
    public void onPlayerUnfreeze() {
        log.add("Player Unfreeze");
    }

    @Override
    public void onKeyCollected() {
        log.add("Key Collected");
    }

    @Override
    public void onTreasureCollected() {
        log.add("Treasure Collected");
    }

    @Override
    public void onDoorOpen() {
        log.add("Door Opened");
    }

    @Override
    public void onPlayerGetsInfo() {
        log.add("Player Gets Info");
    }

    @Override
    public void playerOutOfRangeOfEnemy() {
        log.add("Player out of Range");
    }

    @Override
    public void playerInRangeOfEnemy() {
        log.add("Player in Range");
    }

    @Override
    public void onTimer() {
        log.add("Timer");
    }


    public List<String> getLog() {
        return log;
    }
}
