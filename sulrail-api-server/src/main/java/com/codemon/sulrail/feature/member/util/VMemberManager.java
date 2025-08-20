package com.codemon.sulrail.feature.member.util;

import com.codemon.sulrail.exception.SulrailException;
import com.codemon.sulrail.exception.code.MemberErrorCode;
import com.codemon.sulrail.feature.member.domain.Member;
import com.codemon.sulrail.feature.member.persistence.MemberRepository;
import com.codemon.sulrail.feature.member.persistence.VMemberRepository;
import com.codemon.sulrail.feature.member.persistence.po.VMember;
import com.codemon.sulrail.infra.qdrant.util.VectorUtil;
import com.google.common.primitives.Floats;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
public class VMemberManager {
    private static final String EMBEDDING_TEXT_TEMPLATE = "%s세 %s, MBTI %s 유형의 성격을 가진 여행자로서, 자신의 성향에 맞는 장소를 찾고 싶어 한다. \n" +
            "자연스러운 경험, 음식, 문화, 휴식, 활동적인 체험 중에서 자신이 어울릴 만한 장소를 선호한다.";
    private static final int ORIGIN_RATIO = 9;
    private static final int UPDATE_RATIO = 1;

    private final MemberRepository memberRepository;
    private final VMemberRepository vMemberRepository;
    private final EmbeddingModel embeddingModel;

    public VMember findOrCreateById(Long id) {
        VMember vMember = vMemberRepository.findById(id).orElse(null);
        if (vMember == null) {
            Member member = memberRepository.findByIdAndIsDeletedFalse(id)
                    .orElseThrow(() -> new SulrailException(MemberErrorCode.NOT_FOUND_MEMBER_ID, id.toString()));

            String embeddingText = EMBEDDING_TEXT_TEMPLATE
                    .formatted(member.getAge().toString(), member.getGender().toString(), member.getMbti());
            List<Float> textVector = Floats.asList(embeddingModel.embed(embeddingText));

            vMember = VMember.builder()
                    .id(member.getId())
                    .textVector(textVector)
                    .age(member.getAge())
                    .gender(member.getGender())
                    .mbti(member.getMbti())
                    .build();
            vMemberRepository.save(vMember);
        }

        return vMember;
    }

    public void updateTextVector(Long id, List<Float> textVector) {
        VMember vMember = findOrCreateById(id);

        List<Float> newTextVector = VectorUtil.mergeVectorsByRatio(vMember.getTextVector(), textVector, ORIGIN_RATIO, UPDATE_RATIO);
        vMember.updateTextVector(newTextVector);

        vMemberRepository.save(vMember);
    }
}
