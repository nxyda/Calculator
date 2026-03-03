public class Exp extends Node {
    Node arg;

    Exp(Node arg) {
        this.arg = arg;
    }

    @Override
    double evaluate() {
        return Math.exp(arg.evaluate());
    }

    @Override
    public String toString() {
        String sgn = sign < 0 ? "-" : "";
        return sgn + "exp(" + arg.toString() + ")";
    }

    @Override
    Node diff(Variable var) {
        Prod r = new Prod(new Exp(arg), arg.diff(var));
        return r.simplify();
    }

    @Override
    boolean isZero() {
        return false;
    }

    @Override
    Node simplify() {
        arg = arg.simplify();
        return this;
    }

    @Override
    Node expand() {
        return this;
    }

}
