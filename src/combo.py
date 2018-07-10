from functools import reduce
from itertools import combinations_with_replacement
from decimal import *

target=Decimal('15.05')
prices=list(map(Decimal, ['2.15', '2.75', '3.35', '3.55', '4.20', '5.80']))
a=[combinations_with_replacement(prices, x) for x in range(2,7)]

for i in a:
    for j in i:
        sum=reduce(lambda x, y: x+y, j)
        if sum == target:
            print(j)
