// ====== 德州扑克游戏逻辑 ======

// Firebase 配置
const firebaseConfig = {
  apiKey: "AIzaSyAZl8zbmLRu7dMDroLZCsqWSKln0OlhXbg",
  authDomain: "ggbholdem.firebaseapp.com",
  databaseURL:
    "https://ggbholdem-default-rtdb.asia-southeast1.firebasedatabase.app",
  projectId: "ggbholdem",
  storageBucket: "ggbholdem.firebasestorage.app",
  messagingSenderId: "222107956183",
  appId: "1:222107956183:web:b401d31e3644fa71f2d192",
  measurementId: "G-DK392SQ4TH",
};

let db, roomRef, playersRef, gameRef, chatRef;
let currentRoomId, currentPlayerName;
let myHand = [];
let isMyTurn = false;

// 扑克牌花色和点数
const SUITS = ["♠", "♥", "♦", "♣"];
const RANKS = [
  "2",
  "3",
  "4",
  "5",
  "6",
  "7",
  "8",
  "9",
  "10",
  "J",
  "Q",
  "K",
  "A",
];

// 花色映射（符号 → 英文名称和颜色）
const SUIT_MAP = {
  "♠": { name: "spades", color: "black", symbol: "♠" },
  "♥": { name: "hearts", color: "red", symbol: "♥" },
  "♦": { name: "diamonds", color: "red", symbol: "♦" },
  "♣": { name: "clubs", color: "black", symbol: "♣" },
};

// 初始化
window.addEventListener("DOMContentLoaded", () => {
  // 从 URL 获取房间号
  const urlParams = new URLSearchParams(window.location.search);
  currentRoomId = urlParams.get("room");
  currentPlayerName = localStorage.getItem("poker_player_name");

  if (!currentRoomId || !currentPlayerName) {
    alert("无效的访问！");
    window.location.href = "poker-game-lobby.html";
    return;
  }

  document.getElementById("roomIdDisplay").textContent =
    "🏠 房间: " + currentRoomId;

  initFirebase();
  setupChatInput();
});

// 初始化 Firebase
function initFirebase() {
  if (firebaseConfig.apiKey === "YOUR_API_KEY") {
    showGameStatus("⚠️ 请先配置 Firebase！<br>查看控制台说明");
    console.error("请在 poker-game-logic.js 中配置 Firebase！");
    return;
  }

  try {
    firebase.initializeApp(firebaseConfig);
    db = firebase.database();
    roomRef = db.ref("rooms/" + currentRoomId);
    playersRef = roomRef.child("players");
    gameRef = roomRef.child("game");
    chatRef = roomRef.child("chat");

    // 监听房间数据
    listenToRoom();
    listenToPlayers();
    listenToGame();
    listenToChat();

    // 监听玩家离线
    setupDisconnectHandler();
  } catch (error) {
    console.error("Firebase 初始化失败:", error);
    showGameStatus("Firebase 连接失败！");
  }
}

// 监听房间数据
function listenToRoom() {
  roomRef.on("value", (snapshot) => {
    if (!snapshot.exists()) {
      alert("房间已关闭！");
      window.location.href = "poker-game-lobby.html";
      return;
    }

    const roomData = snapshot.val();
    updateRoomInfo(roomData);
  });
}

// 更新房间信息
function updateRoomInfo(roomData) {
  const playerCount = Object.keys(roomData.players || {}).length;
  document.getElementById("playerCount").textContent = `👥 ${playerCount}/${
    roomData.maxPlayers || 6
  }`;

  if (roomData.game) {
    document.getElementById("potAmount").textContent = roomData.game.pot || 0;
    document.getElementById("potAmountCenter").textContent =
      roomData.game.pot || 0;
  }
}

// 监听玩家列表
function listenToPlayers() {
  playersRef.on("value", (snapshot) => {
    const players = snapshot.val();
    if (!players) return;

    // 清空所有座位
    for (let i = 0; i < 6; i++) {
      const seat = document.getElementById("seat" + i);
      seat.innerHTML = '<div class="player-card">空位</div>';
    }

    // 更新玩家显示
    Object.values(players).forEach((player) => {
      updatePlayerSeat(player);
    });

    // 检查准备状态
    updateReadyStatus(players);
  });
}

// 更新玩家座位显示
function updatePlayerSeat(player) {
  const seat = document.getElementById("seat" + player.position);
  if (!seat) return;

  const isMe = player.name === currentPlayerName;
  const isActive = player.isActive || false;

  seat.innerHTML = `
        <div class="player-card ${isActive ? "active-player" : ""}">
            <div class="player-name">${player.name}${isMe ? " (你)" : ""}</div>
            <div class="player-chips">💰 ${player.chips}</div>
            <div class="player-status">${getPlayerStatus(player)}</div>
            ${
              player.cards
                ? `
                <div class="player-cards">
                    <div class="card-back">🂠</div>
                    <div class="card-back">🂠</div>
                </div>
            `
                : ""
            }
        </div>
    `;
}

// 获取玩家状态文本
function getPlayerStatus(player) {
  if (player.isFolded) return "已弃牌";
  if (player.isAllIn) return "全下";
  if (player.isReady) return "已准备";
  if (player.currentBet > 0) return `下注 ${player.currentBet}`;
  return "等待中";
}

// 更新准备状态
function updateReadyStatus(players) {
  const playerArray = Object.values(players);
  const readyCount = playerArray.filter((p) => p.isReady).length;
  const totalCount = playerArray.length;

  document.getElementById(
    "readyStatus"
  ).textContent = `${readyCount}/${totalCount} 玩家已准备`;

  // 如果所有人都准备且人数>=2，自动开始游戏
  if (readyCount === totalCount && totalCount >= 2) {
    const myPlayer = players[currentPlayerName];
    if (myPlayer && myPlayer.isReady) {
      setTimeout(() => {
        if (myPlayer.position === 0) {
          // 只让第一个玩家触发
          startGame();
        }
      }, 2000);
    }
  }
}

// 监听游戏状态
function listenToGame() {
  gameRef.on("value", (snapshot) => {
    const gameData = snapshot.val();
    if (!gameData) {
      hideGameStatus();
      return;
    }

    // 更新公共牌
    if (gameData.communityCards) {
      updateCommunityCards(gameData.communityCards);
    }

    // 更新我的手牌
    if (gameData.playerHands && gameData.playerHands[currentPlayerName]) {
      updateMyHand(gameData.playerHands[currentPlayerName]);
    }

    // 更新操作按钮
    updateActionButtons(gameData);

    // 显示游戏阶段
    if (gameData.stage) {
      showGameStage(gameData.stage);
    }

    // 显示赢家
    if (gameData.winner) {
      showWinner(gameData.winner);
    }
  });
}

// 更新公共牌
function updateCommunityCards(cards) {
  const container = document.getElementById("communityCards");
  container.innerHTML = "";

  for (let i = 0; i < 5; i++) {
    if (i < cards.length) {
      const card = cards[i];
      const suitInfo = SUIT_MAP[card.suit];
      const div = document.createElement("div");
      div.className = `card ${suitInfo.name}`;
      div.style.color = suitInfo.color === "red" ? "#dc3545" : "#000";
      div.innerHTML = `<div style="font-size: 1.8em; font-weight: bold;">${card.rank}</div><div style="font-size: 2em;">${suitInfo.symbol}</div>`;
      container.appendChild(div);
    } else {
      const div = document.createElement("div");
      div.className = "card-placeholder";
      div.textContent = "🃏";
      container.appendChild(div);
    }
  }
}

// 更新我的手牌
function updateMyHand(cards) {
  myHand = cards;
  const container = document.getElementById("handCards");
  container.innerHTML = "";

  cards.forEach((card) => {
    const suitInfo = SUIT_MAP[card.suit];
    const div = document.createElement("div");
    div.className = `card ${suitInfo.name}`;
    div.style.color = suitInfo.color === "red" ? "#dc3545" : "#000";
    div.innerHTML = `<div style="font-size: 2.2em; font-weight: bold; margin-bottom: 5px;">${card.rank}</div><div style="font-size: 2.5em;">${suitInfo.symbol}</div>`;
    container.appendChild(div);
  });
}

// 更新操作按钮
function updateActionButtons(gameData) {
  const actionButtons = document.getElementById("actionButtons");
  const readyPanel = document.getElementById("readyPanel");
  const raisePanel = document.getElementById("raisePanel");

  if (
    gameData.status === "playing" &&
    gameData.currentPlayer === currentPlayerName
  ) {
    // 显示操作按钮
    actionButtons.style.display = "flex";
    readyPanel.style.display = "none";
    raisePanel.style.display = "none";
    isMyTurn = true;

    // 更新跟注金额
    const callAmount =
      (gameData.currentBet || 0) -
      (gameData.playerBets?.[currentPlayerName] || 0);
    document.getElementById("callAmount").textContent = callAmount;

    // 更新加注滑块
    const myChips = gameData.playerChips?.[currentPlayerName] || 0;
    const slider = document.getElementById("raiseSlider");
    slider.max = myChips;
    slider.min = Math.min((gameData.currentBet || 0) * 2, myChips);
  } else if (gameData.status === "waiting") {
    // 显示准备按钮
    actionButtons.style.display = "none";
    readyPanel.style.display = "block";
    raisePanel.style.display = "none";
    isMyTurn = false;
  } else {
    // 隐藏所有按钮
    actionButtons.style.display = "none";
    readyPanel.style.display = "none";
    raisePanel.style.display = "none";
    isMyTurn = false;
  }
}

// 显示游戏阶段
function showGameStage(stage) {
  const stageNames = {
    preflop: "🎲 翻牌前",
    flop: "🃏 翻牌",
    turn: "🔄 转牌",
    river: "🌊 河牌",
    showdown: "🏆 摊牌",
  };
  showGameStatus(stageNames[stage] || stage, 2000);
}

// 显示赢家
function showWinner(winnerData) {
  const message = `
        🏆 ${winnerData.name} 获胜！<br>
        ${winnerData.handType}<br>
        赢得 ${winnerData.amount} 筹码
    `;
  showGameStatus(message, 5000);

  // 5秒后重置游戏
  setTimeout(() => {
    resetGame();
  }, 5000);
}

// 玩家操作
function playerAction(action) {
  if (!isMyTurn) {
    alert("还没轮到你！");
    return;
  }

  const actionData = {
    player: currentPlayerName,
    action: action,
    amount: 0,
    timestamp: Date.now(),
  };

  if (action === "call") {
    gameRef.child("currentBet").once("value", (snapshot) => {
      const currentBet = snapshot.val() || 0;
      gameRef
        .child("playerBets")
        .child(currentPlayerName)
        .once("value", (betSnapshot) => {
          const myBet = betSnapshot.val() || 0;
          actionData.amount = currentBet - myBet;
          processAction(actionData);
        });
    });
  } else {
    processAction(actionData);
  }
}

// 处理操作
function processAction(actionData) {
  gameRef.child("actions").push(actionData);

  // 更新玩家状态
  if (actionData.action === "fold") {
    playersRef
      .child(currentPlayerName)
      .update({ isFolded: true, isActive: false });
  } else if (actionData.action === "allin") {
    playersRef
      .child(currentPlayerName)
      .update({ isAllIn: true, isActive: false });
  }

  // 移动到下一个玩家
  nextPlayer();
}

// 下一个玩家
function nextPlayer() {
  gameRef.once("value", (snapshot) => {
    const gameData = snapshot.val();
    if (!gameData) return;

    playersRef.once("value", (playersSnapshot) => {
      const players = playersSnapshot.val();
      const playerArray = Object.values(players).sort(
        (a, b) => a.position - b.position
      );

      const currentIndex = playerArray.findIndex(
        (p) => p.name === gameData.currentPlayer
      );
      let nextIndex = (currentIndex + 1) % playerArray.length;

      // 跳过已弃牌和全下的玩家
      let attempts = 0;
      while (
        (playerArray[nextIndex].isFolded || playerArray[nextIndex].isAllIn) &&
        attempts < playerArray.length
      ) {
        nextIndex = (nextIndex + 1) % playerArray.length;
        attempts++;
      }

      if (attempts < playerArray.length) {
        gameRef.update({
          currentPlayer: playerArray[nextIndex].name,
        });

        // 更新活跃状态
        playerArray.forEach((p) => {
          playersRef.child(p.name).update({
            isActive: p.name === playerArray[nextIndex].name,
          });
        });
      }
    });
  });
}

// 显示加注输入
function showRaiseInput() {
  document.getElementById("actionButtons").style.display = "none";
  document.getElementById("raisePanel").style.display = "flex";

  const slider = document.getElementById("raiseSlider");
  const amountDisplay = document.getElementById("raiseAmount");

  slider.oninput = function () {
    amountDisplay.textContent = this.value;
  };
}

// 隐藏加注输入
function hideRaiseInput() {
  document.getElementById("actionButtons").style.display = "flex";
  document.getElementById("raisePanel").style.display = "none";
}

// 确认加注
function confirmRaise() {
  const amount = parseInt(document.getElementById("raiseSlider").value);
  playerAction("raise", amount);
  hideRaiseInput();
}

// 切换准备状态
function toggleReady() {
  playersRef.child(currentPlayerName).once("value", (snapshot) => {
    const player = snapshot.val();
    const newReadyState = !player.isReady;

    playersRef.child(currentPlayerName).update({ isReady: newReadyState });

    const btn = document.querySelector(".btn-ready");
    if (newReadyState) {
      btn.textContent = "取消准备";
      btn.classList.add("ready");
    } else {
      btn.textContent = "准备";
      btn.classList.remove("ready");
    }
  });
}

// 开始游戏
function startGame() {
  playersRef.once("value", (snapshot) => {
    const players = snapshot.val();
    const playerArray = Object.values(players);

    if (playerArray.length < 2) {
      alert("至少需要2名玩家！");
      return;
    }

    // 创建牌堆
    const deck = createDeck();
    shuffleDeck(deck);

    // 发牌
    const hands = {};
    playerArray.forEach((player, index) => {
      hands[player.name] = [deck.pop(), deck.pop()];
    });

    // 初始化游戏状态
    gameRef.set({
      status: "playing",
      stage: "preflop",
      deck: deck,
      playerHands: hands,
      communityCards: [],
      pot: 0,
      currentBet: 10,
      currentPlayer: playerArray[0].name,
      dealerPosition: 0,
      startTime: Date.now(),
    });

    // 设置小盲和大盲
    playersRef.child(playerArray[0].name).update({ currentBet: 5 });
    playersRef.child(playerArray[1].name).update({ currentBet: 10 });

    // 设置第一个活跃玩家
    playersRef.child(playerArray[0].name).update({ isActive: true });

    showGameStatus("游戏开始！", 2000);
  });
}

// 创建牌堆
function createDeck() {
  const deck = [];
  SUITS.forEach((suit) => {
    RANKS.forEach((rank) => {
      deck.push({ suit, rank });
    });
  });
  return deck;
}

// 洗牌
function shuffleDeck(deck) {
  for (let i = deck.length - 1; i > 0; i--) {
    const j = Math.floor(Math.random() * (i + 1));
    [deck[i], deck[j]] = [deck[j], deck[i]];
  }
}

// 重置游戏
function resetGame() {
  gameRef.remove();
  playersRef.once("value", (snapshot) => {
    const players = snapshot.val();
    Object.keys(players).forEach((playerName) => {
      playersRef.child(playerName).update({
        isReady: false,
        isFolded: false,
        isAllIn: false,
        isActive: false,
        currentBet: 0,
      });
    });
  });
}

// 聊天功能
function listenToChat() {
  chatRef.limitToLast(50).on("child_added", (snapshot) => {
    const message = snapshot.val();
    addChatMessage(message);
  });
}

function setupChatInput() {
  const input = document.getElementById("chatInput");
  input.addEventListener("keypress", (e) => {
    if (e.key === "Enter") {
      sendMessage();
    }
  });
}

function sendMessage() {
  const input = document.getElementById("chatInput");
  const message = input.value.trim();

  if (!message) return;

  chatRef.push({
    sender: currentPlayerName,
    message: message,
    timestamp: Date.now(),
  });

  input.value = "";
}

function addChatMessage(data) {
  const container = document.getElementById("chatMessages");
  const div = document.createElement("div");
  div.className = "chat-message";
  div.innerHTML = `
        <span class="sender">${data.sender}:</span>
        <span class="text">${data.message}</span>
    `;
  container.appendChild(div);
  container.scrollTop = container.scrollHeight;
}

// 离开房间
function leaveRoom() {
  if (confirm("确定要离开房间吗？")) {
    playersRef.child(currentPlayerName).remove();
    window.location.href = "poker-game-lobby.html";
  }
}

// 离线处理
function setupDisconnectHandler() {
  playersRef.child(currentPlayerName).onDisconnect().remove();
}

// 显示游戏状态
function showGameStatus(message, duration = 0) {
  const statusDiv = document.getElementById("gameStatus");
  statusDiv.innerHTML = message;
  statusDiv.style.display = "block";

  if (duration > 0) {
    setTimeout(() => {
      hideGameStatus();
    }, duration);
  }
}

// 隐藏游戏状态
function hideGameStatus() {
  document.getElementById("gameStatus").style.display = "none";
}
