
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;


public class Engine {

    private String display = "0";
    private double firstNumber;
    private String operator = "";
    private boolean newNumber = true;

    private final List<String> history = new ArrayList<>();

    public String getDisplay() {
        return display;
    }

    public List<String> getHistory() {
        return new ArrayList<>(history);
    }
    public void clearHistory() {
        history.clear();
    }

    public void inputDigit(String digit) {
        if (display.equals("Error") || newNumber) {
            display = digit;
            newNumber = false;
        } else if (display.replace("-", "").length() < 15) {
            display += digit;
        }
    }

    public void inputDecimal() {
        if (display.equals("Error") || newNumber) {
            display = "0.";
            newNumber = false;
        } else if (!display.contains(".")) {
            display += ".";
        }
    }

    public void chooseOperator(String op) {
        if (display.equals("Error")) return;

        firstNumber = Double.parseDouble(display);
        operator = op;
        newNumber = true;
    }

    public String calculate() {
        if (operator.isEmpty() || display.equals("Error")) {
            return display;
        }

        double secondNumber = Double.parseDouble(display);
        double result;

        String expression = format(firstNumber) + " "
                + operator + " " + format(secondNumber);

        switch (operator) {
            case "+":
                result = firstNumber + secondNumber;
                break;
            case "-":
                result = firstNumber - secondNumber;
                break;
            case "*":
                result = firstNumber * secondNumber;
                break;
            case "/":
                if (secondNumber == 0) {
                    display = "Error";
                    operator = "";
                    newNumber = true;
                    return display;
                }
                result = firstNumber / secondNumber;
                break;
            default:
                return display;
        }

        display = format(result);
        history.add(expression + " = " + display);

        operator = "";
        newNumber = true;

        return display;
    }

    public void delete() {
        if (newNumber || display.equals("Error")) return;

        if (display.length() <= 1 ||
                (display.length() == 2 && display.startsWith("-"))) {
            display = "0";
        } else {
            display = display.substring(0, display.length() - 1);
        }
    }

    public void clearEntry() {
        display = "0";
        newNumber = true;
    }

    public void clearAll() {
        display = "0";
        firstNumber = 0;
        operator = "";
        newNumber = true;
    }

    public void percentage() {
        if (display.equals("Error")) return;

        double value = Double.parseDouble(display);
        display = format(value / 100);
        newNumber = true;
    }

    public void toggleSign() {
        if (display.equals("Error") || display.equals("0")) return;

        display = display.startsWith("-")
                ? display.substring(1)
                : "-" + display;
    }

    public void restoreHistoryResult(String entry) {
        int index = entry.lastIndexOf(" = ");
        if (index >= 0) {
            display = entry.substring(index + 3);
            operator = "";
            newNumber = true;
        }
    }

    private String format(double value) {
        if (!Double.isFinite(value)) return "Error";

        return BigDecimal.valueOf(value)
                .stripTrailingZeros()
                .toPlainString();
    }
}
