public class Engine {

    private String display = "0";

    private double firstNumber;
    private String operator = "";

    private boolean newNumber = true;

    public String getDisplay() {
        return display;
    }

    public void inputDigit(String digit) {

        if (newNumber || display.equals("0")) {
            display = digit;
            newNumber = false;
        } else {
            display += digit;
        }
    }

    public void inputDecimal() {

        if (newNumber) {
            display = "0.";
            newNumber = false;
        } else if (!display.contains(".")) {
            display += ".";
        }
    }

    public void chooseOperator(String op) {

        firstNumber = Double.parseDouble(display);
        operator = op;
        newNumber = true;
    }

    public void calculate() {

        if (operator.isEmpty()) {
            return;
        }

        double secondNumber = Double.parseDouble(display);
        double result = 0;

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
                    display = "Cannot divide by zero";
                    operator = "";
                    newNumber = true;
                    return;
                }

                result = firstNumber / secondNumber;
                break;
        }

        display = formatResult(result);

        operator = "";
        newNumber = true;
    }

    public void clear() {

        display = "0";
        firstNumber = 0;
        operator = "";
        newNumber = true;
    }

    public void delete() {

        if (newNumber) {
            return;
        }

        if (display.length() <= 1 ||
                (display.length() == 2 && display.startsWith("-"))) {

            display = "0";

        } else {

            display = display.substring(0, display.length() - 1);
        }
    }

    public void percentage() {

        double value = Double.parseDouble(display);

        display = formatResult(value / 100);
        newNumber = true;
    }

    public void toggleSign() {

        if (display.equals("0")) {
            return;
        }

        if (display.startsWith("-")) {
            display = display.substring(1);
        } else {
            display = "-" + display;
        }
    }

    private String formatResult(double result) {

        if (!Double.isFinite(result)) {
            return "Error";
        }

        if (result == 0) {
            return "0";
        }

        return java.math.BigDecimal.valueOf(result)
                .stripTrailingZeros()
                .toPlainString();
    }
}