package com.codemon.sulrail.infra.data.config;

import org.hibernate.boot.model.FunctionContributions;
import org.hibernate.dialect.MySQLDialect;
import org.hibernate.query.ReturnableType;
import org.hibernate.query.sqm.function.NamedSqmFunctionDescriptor;
import org.hibernate.query.sqm.function.SqmFunctionRegistry;
import org.hibernate.query.sqm.produce.function.StandardArgumentsValidators;
import org.hibernate.sql.ast.SqlAstNodeRenderingMode;
import org.hibernate.sql.ast.SqlAstTranslator;
import org.hibernate.sql.ast.spi.SqlAppender;
import org.hibernate.sql.ast.tree.SqlAstNode;

import java.util.List;

public class CustomMySQLDialect extends MySQLDialect {
    @Override
    public void initializeFunctionRegistry(FunctionContributions functionContributions) {
        super.initializeFunctionRegistry(functionContributions);

        SqmFunctionRegistry functionRegistry = functionContributions.getFunctionRegistry();
        functionRegistry.register("matchPlace", MatchFunction.INSTANCE);
    }

    static class MatchFunction extends NamedSqmFunctionDescriptor {
        public static final MatchFunction INSTANCE = new MatchFunction();

        public MatchFunction() {
            super(
                    "matchPlace",
                    false,
                    StandardArgumentsValidators.exactly(1),
                    null);
        }

        @Override
        public void render(SqlAppender sqlAppender, List<? extends SqlAstNode> arguments, ReturnableType<?> returnType, SqlAstTranslator<?> translator) {
            sqlAppender.appendSql("MATCH(place_name, place_second_category_name, place_first_category_name) ");

            sqlAppender.appendSql("AGAINST (");
            translator.render(arguments.getFirst(), SqlAstNodeRenderingMode.DEFAULT);
            sqlAppender.appendSql(" IN NATURAL LANGUAGE MODE)");
        }
    }
}
