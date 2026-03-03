public class Cos extends Node {
    Node arg;

    Cos(Node arg) {
        this.arg = arg;
    }
//
    @Override
    double evaluate() {
        return Math.cos(arg.evaluate());
    }

    @Override
    public String toString() {
        String sgn = sign < 0 ? "-" : "";
        return sgn + "cos(" + arg.toString() + ")";
    }

    @Override
    Node diff(Variable var) {
        Prod r = new Prod();
        r.mul(new Constant(-1));
        r.mul(new Sin(arg));
        r.mul(arg.diff(var));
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
            return new Constant(Math.cos(arg.evaluate()));
        }
        return this;
    }

    @Override
    Node expand() {
        return this;
    }

}
