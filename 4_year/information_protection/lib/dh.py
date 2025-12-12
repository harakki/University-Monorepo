import secrets

from .ferma import is_probable_prime
from .pow_mod import pow_mod


def generate_safe_prime(bit_length=256, rounds=5):
    """
    Генерировать безопасное простое p = 2*q + 1, где q также простое.
    Возвращает (p, q).
    bit_length: битовая длина p (рекомендуется >= 2048 для реальной криптографии).
    rounds: количество раундов теста Ферма на простоту.
    """
    if bit_length < 16:
        raise ValueError("bit_length слишком мал для практических нужд")

    while True:
        q = secrets.randbits(bit_length - 1)
        q |= (1 << (bit_length - 2))
        q |= 1
        if not is_probable_prime(q, k=rounds):
            continue
        p = 2 * q + 1
        if is_probable_prime(p, k=rounds):
            return p, q


def find_primitive_root(p: int, q: int, tries: int = 1000) -> int:
    """
    Найти первообразный корень для безопасного простого p = 2*q + 1.
    Для безопасного простого достаточно проверить, что g^2 != 1 mod p и g^q != 1 mod p.
    
    Args:
        p: безопасное простое число
        q: простое число Софи Жермен (p = 2*q + 1)
        tries: количество попыток случайного поиска
    
    Returns:
        Первообразный корень g
    """
    if p <= 3:
        raise ValueError("p должно быть > 3")

    for _ in range(tries):
        g = secrets.randbelow(p - 3) + 2
        # Проверяем неприводимость по факторам 2 и q (p - 1 = 2 * q)
        if pow_mod(g, 2, p) == 1:
            continue
        if pow_mod(g, q, p) == 1:
            continue
        return g

    # Детерминированный перебор как запасной вариант
    for g in range(2, p - 1):
        if pow_mod(g, 2, p) != 1 and pow_mod(g, q, p) != 1:
            return g

    raise ValueError("Не удалось найти первообразный корень для данного p")
