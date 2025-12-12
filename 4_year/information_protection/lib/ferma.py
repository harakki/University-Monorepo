import random

from .extended_gcd import *
from .pow_mod import *


def is_probable_prime(p: int, k: int = 5) -> bool:
    """
    Тест Ферма на простоту.
    
    Args:
        p: число для проверки
        k: количество раундов (чем больше, тем надёжнее)
    Returns:
        True, если p вероятно простое, иначе False
    """
    if p in (2, 3):
        return True
    if p < 2 or p % 2 == 0:
        return False

    for _ in range(k):
        a = random.randint(2, p - 2)
        g, _, _ = extended_gcd(a, p)
        if g != 1:
            return False
        if pow_mod(a, p - 1, p) != 1:
            return False
    return True
