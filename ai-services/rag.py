import os
import fitz  # PyMuPDF
from sentence_transformers import SentenceTransformer
from qdrant_client import QdrantClient
from qdrant_client.models import Distance, VectorParams, PointStruct

# ---------------------------
# CONFIG
# ---------------------------
DOCS_PATH = "docs"
COLLECTION_NAME = "support_docs"
VECTOR_SIZE = 384
BATCH_SIZE = 100
SCORE_THRESHOLD = 0.3

# ---------------------------
# INIT MODELS
# ---------------------------
print("Loading embedding model...")
embedding_model = SentenceTransformer("all-MiniLM-L6-v2")

print("Connecting to Qdrant...")
qdrant = QdrantClient(path="./qdrant_db")

# ---------------------------
# CREATE COLLECTION (SAFE)
# ---------------------------
collections = [c.name for c in qdrant.get_collections().collections]

if COLLECTION_NAME not in collections:
    print("Creating collection...")
    qdrant.create_collection(
        collection_name=COLLECTION_NAME,
        vectors_config=VectorParams(
            size=VECTOR_SIZE,
            distance=Distance.COSINE
        )
    )
else:
    print("Collection already exists.")

# ---------------------------
# LOAD PDFS
# ---------------------------
documents = []

def load_pdfs():
    print("Loading PDFs...")

    if not os.path.exists(DOCS_PATH):
        print("Docs folder not found.")
        return

    for file in os.listdir(DOCS_PATH):
        if file.endswith(".pdf"):
            path = os.path.join(DOCS_PATH, file)

            try:
                doc = fitz.open(path)
                text = ""

                for page in doc:
                    text += page.get_text()

                print(f"Loaded {file}, length = {len(text)}")

                if len(text) > 1000:
                    documents.append({
                        "name": file,
                        "content": text
                    })

            except Exception as e:
                print(f"Error reading {file}: {e}")

# ---------------------------
# CHUNKING
# ---------------------------
def chunk_text(text, chunk_size=500, overlap=100):
    chunks = []
    for i in range(0, len(text), chunk_size - overlap):
        chunks.append(text[i:i + chunk_size])
    return chunks

# ---------------------------
# INDEX INTO QDRANT
# ---------------------------
def index_documents():
    print("Indexing documents...")

    existing_count = qdrant.count(collection_name=COLLECTION_NAME).count
    point_id = existing_count

    all_chunks = []

    for doc in documents:
        chunks = chunk_text(doc["content"])
        for chunk in chunks:
            all_chunks.append((chunk, doc["name"]))

    if not all_chunks:
        print("No chunks to index.")
        return

    # Batch embedding (FASTER)
    texts = [c[0] for c in all_chunks]
    vectors = embedding_model.encode(texts, batch_size=32).tolist()

    points = []
    for i, (chunk, source) in enumerate(all_chunks):
        points.append(
            PointStruct(
                id=point_id + i,
                vector=vectors[i],
                payload={
                    "text": chunk,
                    "source": source
                }
            )
        )

    # Batch upsert
    for i in range(0, len(points), BATCH_SIZE):
        qdrant.upsert(
            collection_name=COLLECTION_NAME,
            points=points[i:i + BATCH_SIZE]
        )

    print(f"Indexed {len(points)} chunks.")

# ---------------------------
# RETRIEVE CONTEXT
# ---------------------------
def retrieve_context(query, top_k=5):
    query_vector = embedding_model.encode(query).tolist()

    results = qdrant.query_points(
        collection_name=COLLECTION_NAME,
        query=query_vector,
        limit=top_k
    ).points

    contexts = []

    for r in results:
        if r.score > 0.3:
            contexts.append(
                f"[{r.payload['source']}]\n{r.payload['text']}"
            )

    if not contexts:
        return ["No relevant policy found. Handle carefully."]
    

    return contexts

# ---------------------------
# INIT PIPELINE
# ---------------------------
existing_count = qdrant.count(collection_name=COLLECTION_NAME).count

if existing_count == 0:
    print("No data found → indexing documents...")
    load_pdfs()
    index_documents()
else:
    print(f"Collection already has {existing_count} vectors → skipping indexing")