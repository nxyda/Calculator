public class Sin extends Node {
    Node arg;

    public Sin(Node arg) {
        this.arg = arg;
    }

    @Override
    double evaluate() {
        return Math.sin(arg.evaluate());
    }

    @Override
    public String toString() {
        String sgn = sign < 0 ? "-" : "";
        return sgn + "sin(" + arg.toString() + ")";
    }

    @Override
    Node diff(Variable var) {
        Prod r = new Prod(new Cos(arg), arg.diff(var));
        return r.simplify();
    }

    @Override
    boolean isZero() {
        return false;
    }

    @Override
    Node simplify() {
        arg = arg.simplify();
        if (arg instanceof Constant) {
            return new Constant(Math.sin(arg.evaluate()));
        }
        return this;
    }

    @Override
    Node expand() {
        return this;
    }
}
