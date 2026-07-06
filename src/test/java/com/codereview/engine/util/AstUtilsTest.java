package com.codereview.engine.util;

import com.codereview.engine.TestSupport;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.expr.IntegerLiteralExpr;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class AstUtilsTest {

    @Test
    void lineCountAndEnclosingClass() {
        CompilationUnit cu = TestSupport.parse("class Foo {\n void bar(){\n int x=1;\n } }");
        MethodDeclaration method = cu.findFirst(MethodDeclaration.class).orElseThrow();

        assertEquals(3, AstUtils.lineCount(method));
        assertEquals(2, AstUtils.beginLine(method));
        assertEquals("Foo", AstUtils.enclosingClassName(method));
        // A method has no *enclosing* method of its own.
        assertNull(AstUtils.enclosingMethodName(method));
    }

    @Test
    void enclosingMethodResolvedForInnerNode() {
        CompilationUnit cu = TestSupport.parse("class Foo {\n void bar(){\n int x=1;\n } }");
        IntegerLiteralExpr literal = cu.findFirst(IntegerLiteralExpr.class).orElseThrow();

        assertEquals("bar", AstUtils.enclosingMethodName(literal));
        assertEquals("Foo", AstUtils.enclosingClassName(literal));
    }
}
