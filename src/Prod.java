import java.util.ArrayList;
import java.util.List;

public class Prod extends Node {
    List<Node> args = new ArrayList<>();

    Prod(){}

    Prod(Node n1){
        args.add(n1);
    }
    Prod(double c){
        this(new Constant(c));
    }

    Prod(Node n1, Node n2){
        args.add(n1);
        args.add(n2);
    }

    Prod(double c, Node n){
        this(new Constant(c), n);
    }

    Prod mul(Node n){
        args.add(n);
        return this;
    }

    Prod mul(double c){
        args.add(new Constant(c));
        return this;
    }


    @Override
    double evaluate() {
        double result =1;
        for (Node n : args) {
            result *= n.evaluate();
        }
        return sign*result;
    }

    int getArgumentsCount(){return args.size();}

    @Override
    public String toString() {
        StringBuilder b = new StringBuilder();
        if (sign < 0) b.append("-");

        for (int i = 0; i < args.size(); i++) {
            Node n = args.get(i);
            String part = n.toString();

            if ((n instanceof Sum) || n.getSign() < 0) {
                part = "(" + part + ")";
            }

            if (i > 0) b.append("*");
            b.append(part);
        }


        return b.toString();
    }

    @Override
    Node diff(Variable var) {
        Sum r = new Sum();
        for (int i = 0; i < args.size(); i++) {
            Prod m = new Prod();
            for (int j = 0; j < args.size(); j++) {
                Node f = args.get(j);
                if (j == i) m.mul(f.diff(var));
                else m.mul(f);
            }
            if (!m.isZero()) r.add(m.simplify());
        }
        if (r.getArgumentsCount() == 0) return new Constant(0);
        if (r.getArgumentsCount() == 1) return r.args.get(0).simplify();
        return r.simplify();
    }


    @Override
    boolean isZero() {
        for (Node n : args) {
            if (n.isZero()) {
                return true;
            }
        }
        return false;
    }

    @Override
    Node simplify() {
        double constVal = 1;
        List<Node> simplified = new ArrayList<>();

        for (Node n : args) {
            Node s = n.simplify();

            if (s.isZero()) return new Constant(0);

            if (s instanceof Constant) {
                constVal *= ((Constant) s).evaluate();
            } else if (s instanceof Prod) {
                simplified.addAll(((Prod) s).args);
            } else {
                simplified.add(s);
            }
        }

        if (simplified.isEmpty()) return new Constant(constVal);
        if (constVal != 1) simplified.add(0, new Constant(constVal));
        if (simplified.size() == 1) return simplified.get(0);

        Prod r = new Prod();
        for (Node n : simplified) r.mul(n);
        return r;
    }

    @Override
    Node expand() {
        if (args.isEmpty()) return this;
        Node result = args.get(0).expand();
        for (int i = 1; i < args.size(); i++) {
            Node next = args.get(i).expand();
            result = mulNodes(result, next);
        }
        return result.simplify();
    }

    private Node mulNodes(Node a, Node b) {
        if (a instanceof Sum) {
            Sum c = new Sum();
            for (Node x : ((Sum)a).args) {
                c.add(new Prod(x, b).expand());
            }
            return c;
        } else if (b instanceof Sum) {
            Sum c = new Sum();
            for (Node y : ((Sum)b).args) {
                c.add(new Prod(a, y).expand());
            }
            return c;
        } else {
            return new Prod(a, b);
        }
    }

}