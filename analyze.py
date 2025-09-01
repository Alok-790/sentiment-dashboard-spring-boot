# analyze.py
import sys
import json
from textblob import TextBlob

def analyze():
    if len(sys.argv) < 2:
        error_response = {"error": "No text provided."}
        print(json.dumps(error_response))
        sys.exit(1)

    text_to_analyze = " ".join(sys.argv[1:])

    blob = TextBlob(text_to_analyze)
    sentiment = blob.sentiment

    result = {
        'text': text_to_analyze,
        'polarity': sentiment.polarity,
        'subjectivity': sentiment.subjectivity
    }

    print(json.dumps(result))

if __name__ == '__main__':
    analyze()