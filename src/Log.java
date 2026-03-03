public class Log extends Node {
    Node arg;

    Log(Node arg) {
        this.arg = arg;
    }

    @Override
    double evaluate() {
        return Math.log(this.arg.evaluate());
    }

    @Override
    public String toString() {
        String sgn = sign < 0 ? "-" : "";
        return sgn + "log(" + arg.toString() + ")";
    }

    @Override
    Node diff(Variable var) {
        Prod r = new Prod(arg.diff(var), new Power(arg, -1));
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
