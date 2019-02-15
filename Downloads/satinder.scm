(define vecadd
    (lambda (listOne listTwo)
        (if (list? listOne)
            (cons(+((car listOne)(car listTwo)))
                (vecadd (cdr listOne) (cdr listTwo)))
        )
        (else (+((car listOne)(car listTwo)))
            (vecadd (cdr listOne)(cdr listTwo))
        )
    )
)

; (trace vecadd)
(display (vecadd '(1 3) '(2 4)))
