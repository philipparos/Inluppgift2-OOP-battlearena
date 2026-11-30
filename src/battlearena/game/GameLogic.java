package battlearena.game;

import battlearena.characters.Fighter;
import battlearena.serverclient.Client;

import java.util.Random;
import java.util.Scanner;

public class GameLogic {

    private GameUtility gameUtility = new GameUtility();
    private final Random randomObject = new Random();
    private BattlePrinter battlePrinter = new BattlePrinter();
    private GameSetUp gameSetUp = new GameSetUp();
    ListHandler listHandler = new ListHandler();
    InputHandler inputHandler = new InputHandler(new Scanner(System.in));


    public void startGameLoop() {
        boolean running = true;
        String matchResult;
        String fighterChoice;
        BattlePrinter.welcomeMessage();


        while(running){
            Player humanPlayer = gameSetUp.createHumanPlayer(inputHandler, listHandler);
            CPUPlayer cpuPlayer = gameSetUp.createCPUPlayer(listHandler);

            battlePrinter.printFighterChoice(humanPlayer);
            battlePrinter.printFighterChoice(cpuPlayer);
            battlePrinter.printBlankLine();

            matchResult = startBattle(humanPlayer.getFighter(), cpuPlayer.getFighter());

            fighterChoice = battlePrinter.buildFighterChoiceString(humanPlayer, cpuPlayer);
            Client.sendResult(fighterChoice);

            if (!matchResult.isBlank()) {
                Client.sendResult(matchResult);
            }
            running = inputHandler.menu();
        }
    }

    public String startBattle(Fighter player1, Fighter player2) {
        boolean isPlayerTurn = randomObject.nextBoolean();
        String winnerAndLoser = " ";
        player1.resetHp();
        player2.resetHp();

        battlePrinter.printBattleStart(player1, player2, isPlayerTurn);
        battlePrinter.printBlankLine();

        while (player1.isAlive() && player2.isAlive()) {

            Fighter attacker = isPlayerTurn ? player1 : player2;
            Fighter defender = isPlayerTurn ? player2 : player1;

           gameUtility.firstAttack(attacker, defender);

            if (!defender.isAlive())  {
                battlePrinter.printMatchConclusion(attacker, defender);
                winnerAndLoser = battlePrinter.buildMatchConclusionString(attacker, defender);
                break;
            }

            gameUtility.secondAction(attacker, defender);

            if (!defender.isAlive()) {
                battlePrinter.printMatchConclusion(attacker, defender);
                winnerAndLoser = battlePrinter.buildMatchConclusionString(attacker, defender);
                break;
            }

            try {
                Thread.sleep(1500);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.out.println("Game interrupted: " + e.getMessage());
            }

            isPlayerTurn = !isPlayerTurn;
        }
        return winnerAndLoser;
    }
}