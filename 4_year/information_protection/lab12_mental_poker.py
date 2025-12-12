import itertools
import random
import secrets
from dataclasses import dataclass, field
from enum import Enum
from typing import List, Tuple

from lib.extended_gcd import extended_gcd
from lib.ferma import is_probable_prime
from lib.pow_mod import pow_mod
from lib.utils import modinv


# ===================== КРИПТОГРАФИЯ ДЛЯ МИНДАЛЬНОГО ПОКЕРА =====================

def generate_large_prime(bits: int = 256) -> int:
    """Генерация большого простого числа для SRA шифрования."""
    while True:
        candidate = secrets.randbits(bits)
        candidate |= (1 << (bits - 1)) | 1  # Гарантия нужной длины и нечётности
        if is_probable_prime(candidate, k=20):
            return candidate


def generate_sra_keys(p: int) -> Tuple[int, int]:
    """
    Генерация ключей для SRA шифрования.
    
    SRA использует коммутативное шифрование:
    E_a(E_b(m)) = E_b(E_a(m)) = m^(e_a * e_b) mod p
    
    Ключи (e, d) удовлетворяют: e * d = 1 (mod p-1)
    
    Returns:
        (e, d) - пара ключей для шифрования/дешифрования
    """
    phi = p - 1
    while True:
        # [2, \phi-1]
        e = secrets.randbelow(phi - 2) + 2
        # ex + phi y = НОД(e, phi)
        gcd, _, _ = extended_gcd(e, phi)
        if gcd == 1:
            # ed (mod p-1) = 1
            # ed = k*(p-1) + 1
            # ed - k*(p-1) = 1
            #
            # a = e; x = d; b = p-1; y = -k
            # a      x    + b        y      = 1
            #
            # d (mod p-1) = e^(-1)
            d = modinv(e, phi)
            return e, d


def sra_encrypt(message: int, e: int, p: int) -> int:
    """Шифрование SRA: c = m^e mod p"""
    return pow_mod(message, e, p)


def sra_decrypt(ciphertext: int, d: int, p: int) -> int:
    """Дешифрование SRA: m = c^d mod p"""
    return pow_mod(ciphertext, d, p)


# ===================== КАРТОЧНАЯ КОЛОДА =====================

class Suit(Enum):
    """Масти карт."""
    HEARTS = "♥"  # Червы
    DIAMONDS = "♦"  # Бубны
    CLUBS = "♣"  # Трефы
    SPADES = "♠"  # Пики


class Rank(Enum):
    """Достоинства карт."""
    TWO = (2, "2")
    THREE = (3, "3")
    FOUR = (4, "4")
    FIVE = (5, "5")
    SIX = (6, "6")
    SEVEN = (7, "7")
    EIGHT = (8, "8")
    NINE = (9, "9")
    TEN = (10, "10")
    JACK = (11, "J")
    QUEEN = (12, "Q")
    KING = (13, "K")
    ACE = (14, "A")


@dataclass
class Card:
    """Представление игральной карты."""
    rank: Rank
    suit: Suit

    def __str__(self) -> str:
        return f"{self.rank.value[1]}{self.suit.value}"

    def to_int(self) -> int:
        """Конвертация карты в уникальное число для шифрования."""
        # Номер от 1 до 52
        suits = list(Suit)
        ranks = list(Rank)
        return suits.index(self.suit) * 13 + ranks.index(self.rank) + 2

    @staticmethod
    def from_int(n: int) -> 'Card':
        """Создание карты из числового представления."""
        n -= 1  # Привести к 0-индексации
        suits = list(Suit)
        ranks = list(Rank)
        suit = suits[n // 13]
        rank = ranks[n % 13]
        return Card(rank, suit)


def create_deck() -> List[Card]:
    """Создание стандартной колоды из 52 карт."""
    deck = []
    for suit in Suit:
        for rank in Rank:
            deck.append(Card(rank, suit))
    return deck


# ===================== ИГРОК =====================

@dataclass
class Player:
    """Представление игрока в ментальном покере."""
    name: str
    player_id: int
    encryption_key: int = 0
    decryption_key: int = 0
    hand: List[Card] = field(default_factory=list)
    encrypted_hand: List[int] = field(default_factory=list)

    def generate_keys(self, p: int):
        """Генерация SRA ключей для игрока."""
        self.encryption_key, self.decryption_key = generate_sra_keys(p)


# ===================== ПРОТОКОЛ МЕНТАЛЬНОГО ПОКЕРА =====================

@dataclass
class MentalPokerProtocol:
    """
    Реализация протокола ментального покера.
    
    Этапы протокола:
    1. Генерация общего простого числа p
    2. Каждый игрок генерирует свои ключи (e_i, d_i)
    3. Первый игрок шифрует все карты своим ключом и перемешивает
    4. Каждый следующий игрок дополнительно шифрует и перемешивает
    5. Раздача: для каждой карты игрока все остальные снимают своё шифрование
    6. Игрок дешифрует свою карту последним
    """
    num_players: int
    prime_bits: int = 256

    p: int = 0
    players: List[Player] = field(default_factory=list)
    original_deck: List[int] = field(default_factory=list)
    encrypted_deck: List[int] = field(default_factory=list)
    community_cards: List[Card] = field(default_factory=list)
    log: List[str] = field(default_factory=list)

    def __post_init__(self):
        """Инициализация протокола."""
        self.log = []
        self.players = []
        self.original_deck = []
        self.encrypted_deck = []
        self.community_cards = []

    def add_log(self, message: str):
        """Добавление записи в лог."""
        self.log.append(message)

    def setup(self):
        """Настройка протокола: генерация простого числа и создание игроков."""
        self.add_log("ЭТАП 1: ИНИЦИАЛИЗАЦИЯ ПРОТОКОЛА")
        self.add_log("=" * 60)

        # Генерация общего простого числа
        self.add_log(f"Генерация {self.prime_bits}-битного простого числа p...")
        self.p = generate_large_prime(self.prime_bits)
        self.add_log(f"p = {self.p}")
        self.add_log(f"Длина p: {self.p.bit_length()} бит")

        # Создание игроков и генерация ключей
        self.add_log("\n")
        self.add_log("ЭТАП 2: ГЕНЕРАЦИЯ КЛЮЧЕЙ ИГРОКОВ")
        self.add_log("=" * 60)

        for i in range(self.num_players):
            player = Player(name=f"Игрок {i + 1}", player_id=i)
            player.generate_keys(self.p)
            self.players.append(player)
            self.add_log(f"\n{player.name}:")
            self.add_log(f"  Ключ шифрования e = {player.encryption_key}")
            self.add_log(f"  Ключ дешифрования d = {player.decryption_key}")

            # Верификация ключей
            test_msg = 42
            encrypted = sra_encrypt(test_msg, player.encryption_key, self.p)
            decrypted = sra_decrypt(encrypted, player.decryption_key, self.p)
            self.add_log(f"  Проверка: {test_msg} -> E({test_msg}) = {encrypted} -> D(E({test_msg})) = {decrypted}")
            assert decrypted == test_msg, "Ошибка верификации ключей!"

        # Создание колоды
        deck = create_deck()
        self.original_deck = [card.to_int() for card in deck]
        self.add_log(f"\nСоздана колода из {len(self.original_deck)} карт")

    def encrypt_and_shuffle(self):
        """
        Шифрование и перемешивание
        Каждый игрок шифрует все карты своим ключом и перемешивает колоду.
        """
        self.add_log("\n")
        self.add_log("ЭТАП 3: ШИФРОВАНИЕ И ПЕРЕМЕШИВАНИЕ")
        self.add_log("=" * 60)

        current_deck = self.original_deck.copy()
        # Вывести все карты колоды до шифрования
        self.add_log("\nКолода до шифрования (все карты):")
        for idx, card_int in enumerate(current_deck, start=1):
            try:
                card_obj = Card.from_int(card_int)
                self.add_log(f"  {idx:2d}: {card_obj} ({card_int})")
            except Exception:
                self.add_log(f"  {idx:2d}: <invalid:{card_int}>")

        for player in self.players:
            self.add_log(f"\n{player.name} шифрует колоду...")

            # Зашифровать каждую карту
            encrypted_deck = []
            for card in current_deck:
                encrypted_card = sra_encrypt(card, player.encryption_key, self.p)
                encrypted_deck.append(encrypted_card)

            # Перемешать колоду
            random.shuffle(encrypted_deck)
            current_deck = encrypted_deck

            self.add_log(f"  Зашифровано {len(current_deck)} карт")
            self.add_log(f"  Пример: первая карта = {current_deck[0]}")

        self.encrypted_deck = current_deck
        self.add_log(f"\nФинальная зашифрованная колода содержит {len(self.encrypted_deck)} карт")
        # Вывести все карты колоды после шифрования
        self.add_log("\nЗашифрованная колода (все карты):")
        for idx, enc_card in enumerate(self.encrypted_deck, start=1):
            self.add_log(f"  {idx:2d}: {enc_card}")

    def deal_cards(self, cards_per_player: int = 2):
        """
        Раздача карт игрокам.
        
        Для раскрытия карты:
        1. Все игроки, кроме получателя, снимают своё шифрование
        2. Получатель снимает своё шифрование последним и видит карту
        """
        self.add_log("\n")
        self.add_log("ЭТАП 4: РАЗДАЧА КАРТ (по 2 карты каждому игроку)")
        self.add_log("=" * 60)

        deck_index = 0

        for player in self.players:
            self.add_log(f"\n--- Раздача карт для {player.name} ---")
            player.hand = []
            player.encrypted_hand = []

            for card_num in range(cards_per_player):
                encrypted_card = self.encrypted_deck[deck_index]
                deck_index += 1

                self.add_log(f"\n  Карта {card_num + 1}:")
                self.add_log(f"    Зашифрованное значение: {encrypted_card}")

                # Все игроки, кроме текущего, снимают своё шифрование
                current_value = encrypted_card
                for other_player in self.players:
                    if other_player.player_id != player.player_id:
                        new_value = sra_decrypt(current_value, other_player.decryption_key, self.p)
                        self.add_log(f"    {other_player.name} снимает шифрование: {current_value} -> {new_value}")
                        current_value = new_value

                # Текущий игрок снимает своё шифрование последним
                final_value = sra_decrypt(current_value, player.decryption_key, self.p)
                self.add_log(f"    {player.name} снимает шифрование: {current_value} -> {final_value}")

                # Преобразовать в карту
                card = Card.from_int(final_value)
                player.hand.append(card)
                player.encrypted_hand.append(encrypted_card)

                self.add_log(f"    Раскрытая карта: {card}")

    def deal_community_cards(self, num_cards: int = 5):
        """
        Раздача общих карт на стол (для техасского холдема).
        Все игроки совместно расшифровывают карты.
        """
        self.add_log("\n")
        self.add_log("ЭТАП 5: РАЗДАЧА ОБЩИХ КАРТ НА СТОЛ (5 карт)")
        self.add_log("=" * 60)

        # Использовать карты после раздачи игрокам
        deck_index = len(self.players) * 2
        self.community_cards = []

        for i in range(num_cards):
            encrypted_card = self.encrypted_deck[deck_index + i]

            self.add_log(f"\n  Карта {i + 1} на столе:")
            self.add_log(f"    Зашифрованное значение: {encrypted_card}")

            # Все игроки снимают шифрование
            current_value = encrypted_card
            for player in self.players:
                new_value = sra_decrypt(current_value, player.decryption_key, self.p)
                self.add_log(f"    {player.name} снимает шифрование: {current_value} -> {new_value}")
                current_value = new_value

            card = Card.from_int(current_value)
            self.community_cards.append(card)
            self.add_log(f"    Раскрытая карта: {card}")

    def verify_protocol(self):
        """
        Верификация честности протокола.
        После игры проверяем, что все операции были корректными.
        """
        self.add_log("\n")
        self.add_log("ЭТАП 6: ВЕРИФИКАЦИЯ ПРОТОКОЛА")
        self.add_log("=" * 60)

        # Проверить коммутативность шифрования
        self.add_log("\nПроверка независимости от перемены порядка шифрования SRA...")
        test_card = 17

        if len(self.players) >= 2:
            p1, p2 = self.players[0], self.players[1]

            # E1(E2(m))
            e1_e2 = sra_encrypt(sra_encrypt(test_card, p1.encryption_key, self.p),
                                p2.encryption_key, self.p)
            # E2(E1(m))
            e2_e1 = sra_encrypt(sra_encrypt(test_card, p2.encryption_key, self.p),
                                p1.encryption_key, self.p)

            self.add_log(f"  E1(E2({test_card})) = {e1_e2}")
            self.add_log(f"  E2(E1({test_card})) = {e2_e1}")
            self.add_log(f"  Коммутативность: {'Подтверждена' if e1_e2 == e2_e1 else 'Нарушена'}")

            # Проверка полной расшифровки
            decrypted = sra_decrypt(sra_decrypt(e1_e2, p1.decryption_key, self.p),
                                    p2.decryption_key, self.p)
            self.add_log(f"  D2(D1(E1(E2({test_card})))) = {decrypted}")
            self.add_log(f"  Корректность расшифровки: {'+' if decrypted == test_card else '-'}")


# ===================== ОЦЕНКА КОМБИНАЦИЙ ПОКЕРА =====================

class HandRank(Enum):
    """Ранги покерных комбинаций."""
    HIGH_CARD = (1, "Старшая карта")
    PAIR = (2, "Пара")
    TWO_PAIR = (3, "Две пары")
    THREE_OF_A_KIND = (4, "Тройка")
    STRAIGHT = (5, "Стрит")
    FLUSH = (6, "Флеш")
    FULL_HOUSE = (7, "Фулл-хаус")
    FOUR_OF_A_KIND = (8, "Каре")
    STRAIGHT_FLUSH = (9, "Стрит-флеш")
    ROYAL_FLUSH = (10, "Роял-флеш")


def evaluate_hand(cards: List[Card]) -> Tuple[HandRank, List[int]]:
    """
    Оценка покерной комбинации.
    Возвращает (ранг комбинации, кикеры для разрешения ничьей).
    """
    if len(cards) < 5:
        return HandRank.HIGH_CARD, sorted([c.rank.value[0] for c in cards], reverse=True)

    # Сортировка по достоинству
    ranks = sorted([c.rank.value[0] for c in cards], reverse=True)
    suits = [c.suit for c in cards]

    # Подсчитать повторения
    rank_counts = {}
    for r in ranks:
        rank_counts[r] = rank_counts.get(r, 0) + 1

    counts = sorted(rank_counts.values(), reverse=True)
    unique_ranks = sorted(rank_counts.keys(), key=lambda x: (rank_counts[x], x), reverse=True)

    # Проверить на флеш
    is_flush = len(set(suits)) == 1

    # Проверить на стрит
    is_straight = False
    straight_high = 0
    sorted_unique = sorted(set(ranks), reverse=True)

    if len(sorted_unique) >= 5:
        for i in range(len(sorted_unique) - 4):
            if sorted_unique[i] - sorted_unique[i + 4] == 4:
                is_straight = True
                straight_high = sorted_unique[i]
                break

        # Проверить A-2-3-4-5 (колесо)
        if not is_straight and {14, 2, 3, 4, 5}.issubset(set(ranks)):
            is_straight = True
            straight_high = 5

    # Определить комбинацию
    if is_straight and is_flush:
        if straight_high == 14:
            return HandRank.ROYAL_FLUSH, [14]
        return HandRank.STRAIGHT_FLUSH, [straight_high]

    if counts[0] == 4:
        return HandRank.FOUR_OF_A_KIND, unique_ranks

    if counts[0] == 3 and len(counts) > 1 and counts[1] >= 2:
        return HandRank.FULL_HOUSE, unique_ranks

    if is_flush:
        return HandRank.FLUSH, ranks[:5]

    if is_straight:
        return HandRank.STRAIGHT, [straight_high]

    if counts[0] == 3:
        return HandRank.THREE_OF_A_KIND, unique_ranks

    if counts[0] == 2 and len(counts) > 1 and counts[1] == 2:
        return HandRank.TWO_PAIR, unique_ranks

    if counts[0] == 2:
        return HandRank.PAIR, unique_ranks

    return HandRank.HIGH_CARD, ranks[:5]


def _compare_hand_results(rank_a, kickers_a, rank_b, kickers_b) -> int:
    """Сравнить два результата: возвращает 1 если A лучше, -1 если B лучше, 0 если ничья."""
    ra = rank_a.value[0] if hasattr(rank_a, "value") else rank_a
    rb = rank_b.value[0] if hasattr(rank_b, "value") else rank_b
    if ra != rb:
        return 1 if ra > rb else -1
    # Лексикографическое сравнение кикеров
    la, lb = list(kickers_a), list(kickers_b)
    # Дополнить нулями до одинаковой длины
    maxlen = max(len(la), len(lb))
    la += [0] * (maxlen - len(la))
    lb += [0] * (maxlen - len(lb))
    if la != lb:
        return 1 if la > lb else -1
    return 0


def _best_hand_from_seven(cards: List[Card]) -> Tuple[HandRank, List[int], List[Card]]:
    """Из списка до 7 карт выбирает лучшую 5-карточную комбинацию.
    Возвращает (ранг, кикеры, используемые 5 карт)."""
    best_rank = None
    best_kickers = []
    best_combo = None
    for combo in itertools.combinations(cards, 5):
        rank, kickers = evaluate_hand(list(combo))
        if best_rank is None or _compare_hand_results(rank, kickers, best_rank, best_kickers) > 0:
            best_rank = rank
            best_kickers = kickers
            best_combo = list(combo)
    return best_rank, best_kickers, best_combo


def main():
    try:
        num_players_input = input("Введите количество игроков (2-6, по умолчанию 2): ").strip()
        num_players = int(num_players_input) if num_players_input else 2
    except ValueError:
        print("Неверный ввод, используется 2 игрока.")
        num_players = 2
    num_players = max(2, min(6, num_players))

    try:
        bits_input = input("Введите размер простого числа в битах (минимум 64, по умолчанию 256): ").strip()
        prime_bits = int(bits_input) if bits_input else 256
    except ValueError:
        prime_bits = 256
    prime_bits = max(64, prime_bits)

    protocol = MentalPokerProtocol(num_players=num_players, prime_bits=prime_bits)
    protocol.setup()
    protocol.encrypt_and_shuffle()
    protocol.deal_cards()
    protocol.deal_community_cards()
    protocol.verify_protocol()

    # Вывести лог
    print("\n".join(protocol.log))

    # Показать руки игроков и оценить лучшую комбинацию
    results = []
    for player in protocol.players:
        print(f"\n{player.name}:")
        print("  Закрытые карты:", ", ".join(str(c) for c in player.hand))
        combined = player.hand + protocol.community_cards
        rank, kickers, combo = _best_hand_from_seven(combined)
        results.append((player, rank, kickers, combo))
        print(
            f"  Лучшая комбинация: {rank.name} ({rank.value[1]}), карты: {', '.join(str(c) for c in combo)}, кикеры: {kickers}")

    # Определить победителя(ей)
    winner_idxs = [0]
    for i in range(1, len(results)):
        _, r_i, k_i, _ = results[i]
        _, r_w, k_w, _ = results[winner_idxs[0]]
        cmp = _compare_hand_results(r_i, k_i, r_w, k_w)
        if cmp > 0:
            winner_idxs = [i]
        elif cmp == 0:
            winner_idxs.append(i)

    if len(winner_idxs) == 1:
        winner = results[winner_idxs[0]][0]
        print(f"\nПобедитель: {winner.name}")
    else:
        names = ", ".join(results[i][0].name for i in winner_idxs)
        print(f"\nНичья между: {names}")


if __name__ == "__main__":
    main()
