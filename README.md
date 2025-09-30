# Thread-Safe Counter avec ReentrantLock

Une implémentation d'un compteur thread-safe utilisant `ReentrantLock` pour gérer la concurrence, avec des tests unitaires démontrant la sécurité des threads dans un environnement multi-threadé.

## 🎯 Concepts utilisés

### **Locks explicites avec ReentrantLock**
- **ReentrantLock** : Verrou réentrant pour contrôler l'accès concurrent
- **lock() / unlock()** : Verrouillage manuel et explicite des sections critiques
- **Try-finally pattern** : Garantit le déverrouillage même en cas d'exception

### **Thread Safety**
- **Section critique protégée** : Les opérations sur le compteur sont atomiques
- **Exclusion mutuelle** : Un seul thread peut modifier le compteur à la fois
- **Visibilité garantie** : Les modifications sont visibles par tous les threads

### **Tests de concurrence**
- **JUnit 5** : Framework de tests unitaire moderne
- **ExecutorService** : Pool de 10 threads pour simuler la concurrence
- **awaitTermination()** : Attente de la fin de toutes les tâches
- **Assertions** : Vérification de la cohérence des résultats

### **Pattern Try-Finally pour les verrous**
- **Sécurité garantie** : Le verrou est toujours libéré, même si une exception survient
- **Prévention des deadlocks** : Évite les blocages permanents
- **Best practice** : Pattern recommandé pour les locks explicites

## 🏗️ Architecture

```
ThreadSafeCounter
├── counter (int) : Variable partagée
├── lock (ReentrantLock) : Mécanisme de synchronisation
├── increment() : Incrémente de manière thread-safe
└── getCounter() : Lecture thread-safe du compteur

ThreadSafeCounterTest
├── Pool de 10 threads
├── 1000 incrémentations concurrentes
└── Vérifie que counter = 1000
```

## 🚀 Installation et exécution

### Prérequis
- Java JDK 8 ou supérieur
- JUnit 5 (Jupiter)
- Maven ou Gradle (pour les dépendances de test)

### Dépendances Maven

```xml
<dependency>
    <groupId>org.junit.jupiter</groupId>
    <artifactId>junit-jupiter-api</artifactId>
    <version>5.10.0</version>
    <scope>test</scope>
</dependency>
```

### Compilation et exécution des tests

```bash
# Avec Maven
mvn test

# Avec Gradle
gradle test

# Directement avec javac et JUnit
javac -cp junit-platform-console-standalone.jar *.java
java -jar junit-platform-console-standalone.jar --class-path . --scan-class-path
```

## 📝 Fonctionnement

### Scénario de test

Le test lance **1000 incrémentations** réparties sur **10 threads** :

```java
ThreadSafeCounter counter = new ThreadSafeCounter();
ExecutorService executor = Executors.newFixedThreadPool(10);

// 1000 tâches soumises au pool de 10 threads
for (int i = 0; i < 1000; i++) {
    executor.submit(counter::increment);
}

// Résultat attendu: counter = 1000
```

### Garanties de sécurité

**Avec ReentrantLock :**
```
Thread 1: lock() → counter++ → unlock() ✅
Thread 2: lock() [attend] → counter++ → unlock() ✅
Thread 3: lock() [attend] → counter++ → unlock() ✅
...
Résultat final: 1000 (correct)
```

**Sans synchronisation (race condition) :**
```
Thread 1: lit 0 → calcule 1 → écrit 1
Thread 2: lit 0 → calcule 1 → écrit 1  ❌
...
Résultat final: ~850 (incorrect)
```

## 🔧 Fonctionnalités

- **Incrémentation thread-safe** avec `increment()`
- **Lecture thread-safe** avec `getCounter()`
- **Protection contre les race conditions**
- **Libération garantie des verrous** avec try-finally
- **Test de charge** simulant 1000 opérations concurrentes

## 📚 Points d'apprentissage

Ce projet illustre :
- **L'utilisation de ReentrantLock** pour la synchronisation explicite
- **La différence avec synchronized** : Plus de contrôle et de flexibilité
- **Le pattern try-finally** obligatoire avec les locks manuels
- **Les tests de concurrence** avec JUnit et ExecutorService
- **La prévention des race conditions** dans les accès partagés
- **L'importance de la thread-safety** en programmation concurrente

## ⚖️ ReentrantLock vs Synchronized

### Avantages de ReentrantLock
- ✅ Tentative de verrouillage avec timeout (`tryLock()`)
- ✅ Interruption possible pendant l'attente (`lockInterruptibly()`)
- ✅ Vérification de l'état (`isLocked()`, `isHeldByCurrentThread()`)
- ✅ Fairness configurable (file d'attente équitable)

### Quand utiliser synchronized ?
- ✅ Cas simples sans besoins avancés
- ✅ Syntaxe plus concise et lisible
- ✅ Gestion automatique du unlock

### Pattern recommandé avec ReentrantLock
```java
lock.lock();
try {
    // section critique
} finally {
    lock.unlock(); // TOUJOURS dans finally