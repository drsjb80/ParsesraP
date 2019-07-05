from functools import reduce
from itertools import combinations_with_replacement
from decimal import *

prices=list(map(Decimal, ['2.15', '2.75', '3.35', '3.55', '4.20', '5.80']))
combos=[combinations_with_replacement(prices, x) for x in range(2,8)]

'''
for combo in combos:
    print(list(filter(lambda x: x == Decimal('15.05'), map(sum, combo))))
'''

for combo in combos:
    for j in combo:
        if sum(j) == Decimal('15.05'):
            print(j)
