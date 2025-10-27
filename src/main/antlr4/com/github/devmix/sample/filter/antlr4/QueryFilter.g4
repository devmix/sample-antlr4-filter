grammar QueryFilter;

filter: expr EOF;

expr      : left=expr op=(AND | OR) right=expr      # logicalExpr
          | LPAREN expr RPAREN                      # parenExpr
          | operand                                 # operandExpr
          ;

operand   : field op=(EQ | NE | LT | LTE | GT | GTE) value           # compareExpr
          | field op=(IS_NULL | IS_NOT_NULL)                         # nullCheckExpr
          | field op=(LIKE | ILIKE) STRING                           # stringPatternExpr
          | field op=(IN | NOT_IN) LPAREN valueList RPAREN           # inExpr
          ;

valueList : value (',' value)*;

value     : type=(STRING | INTEGER | FLOAT | BOOLEAN | NULL)
          ;

field     : IDENTIFIER ('.' IDENTIFIER)* // Support nested fields (e.g., user.name)
          ;

// LOGICAL OPERATORS

AND         : 'and' | 'AND';
OR          : 'or' | 'OR';

// COMPARE OPERATORS

EQ          : 'eq' | '=' | '==';
NE          : 'ne' | '!=' | '<>';
LT          : 'lt' | '<';
LTE         : 'lte' | '<=';
GT          : 'gt' | '>';
GTE         : 'gte' | '>=';
IS_NULL     : 'is' (' '? 'null');
IS_NOT_NULL : 'is' (' '? 'not') (' '? 'null');
LIKE        : 'like';       // field ilike "%asd%"
ILIKE       : 'ilike';      // field like "%asd%"
IN          : 'in';
NOT_IN      : 'not' (' '? 'in');

// ATOMS

STRING      : DQUOTE (~["\\\r\n] | '\\' ["\\])* DQUOTE
            | SQUOTE (~['\\\r\n] | '\\' ['\\])* SQUOTE
            ;
INTEGER     : [+-]? [0-9]+
            ;
FLOAT       : [+-]? [0-9]+ '.' [0-9]+
            ;
BOOLEAN     : 'true'
            | 'false'
            ;
NULL        : 'null'
            ;
IDENTIFIER  : [a-zA-Z_] [a-zA-Z_0-9]*;

// GROUPING CHARS

LPAREN      : '('
            ;
RPAREN      : ')'
            ;
SQUOTE      : '\''
            ;
DQUOTE      : '"'
            ;

// WHITE SPACES & COMMENTS

WS          : [ \r\n\t]+ -> skip
            ;
COMMENT     : '/*' .*? '*/' -> skip
            ;
LINE_COMMENT: '//' ~[\r\n]* -> skip
            ;